package com.retail.dolphincfd.network

import android.util.Log
import com.google.gson.Gson
import com.retail.dolphincfd.data.CustomerDisplayDetails
import com.retail.dolphincfd.util.NetworkUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.java_websocket.WebSocket
import org.java_websocket.handshake.ClientHandshake
import org.java_websocket.server.WebSocketServer
import java.net.InetSocketAddress

/**
 * WebSocket Server that runs on the CFD device
 * POS systems connect to this server to send customer display data
 */
class WebSocketServerService(
    private val onMessageReceived: (CustomerDisplayDetails) -> Unit
) {
    private val gson = Gson()
    private var server: WebSocketServer? = null
    private val port = 8080
    
    private val _isRunning = MutableStateFlow<Boolean>(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()
    
    private val _connectedClients = MutableStateFlow<Int>(0)
    val connectedClients: StateFlow<Int> = _connectedClients.asStateFlow()
    
    fun start() {
        if (server != null && _isRunning.value) {
            Log.w(TAG, "WebSocket server is already running")
            return
        }
        
        val localIp = NetworkUtils.getLocalIpAddress()
        if (localIp == null) {
            Log.e(TAG, "Cannot start server: Unable to get local IP address")
            return
        }
        
        val address = InetSocketAddress(port)
        server = object : WebSocketServer(address) {
            override fun onOpen(conn: WebSocket, handshake: ClientHandshake) {
                val clientIp = conn.remoteSocketAddress.address.hostAddress
                Log.d(TAG, "Client connected from $clientIp")
                _connectedClients.value = _connectedClients.value + 1
            }
            
            override fun onClose(conn: WebSocket, code: Int, reason: String, remote: Boolean) {
                val clientIp = conn.remoteSocketAddress.address.hostAddress
                Log.d(TAG, "Client disconnected from $clientIp: $reason (code: $code)")
                _connectedClients.value = (_connectedClients.value - 1).coerceAtLeast(0)
            }
            
            override fun onMessage(conn: WebSocket, message: String) {
                val clientIp = conn.remoteSocketAddress.address.hostAddress
                Log.d(TAG, "Received message from $clientIp (${message.length} chars)")
                
                try {
                    // Parse the incoming message as CustomerDisplayDetails
                    val details = if (message.contains("isCashSelected")) {
                        // Handle CartDisplayData format
                        val cartData = gson.fromJson(message, com.retail.dolphincfd.ui.screens.CartDisplayData::class.java)
                        convertCartDisplayDataToCustomerDisplayDetails(cartData)
                    } else {
                        // Parse as CustomerDisplayDetails
                        gson.fromJson(message, CustomerDisplayDetails::class.java)
                    }
                    
                    Log.d(TAG, "Parsed message successfully: status=${details.status}, items=${details.cartItems.size}")
                    onMessageReceived(details)
                } catch (e: Exception) {
                    Log.e(TAG, "Error parsing message from $clientIp: ${e.message}", e)
                    Log.e(TAG, "Message content: $message")
                }
            }
            
            override fun onError(conn: WebSocket?, ex: Exception?) {
                val clientInfo = conn?.remoteSocketAddress?.address?.hostAddress ?: "unknown"
                Log.e(TAG, "WebSocket error from $clientInfo: ${ex?.message}", ex)
            }
            
            override fun onStart() {
                Log.d(TAG, "WebSocket server started on port $port")
                Log.d(TAG, "Server accessible at: ws://$localIp:$port/customer-display")
                _isRunning.value = true
            }
        }
        
        try {
            server?.start()
            Log.d(TAG, "WebSocket server successfully started on port $port")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to start WebSocket server: ${e.message}", e)
            _isRunning.value = false
            server = null
        }
    }
    
    fun stop() {
        try {
            server?.stop()
            Log.d(TAG, "WebSocket server stopped")
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping WebSocket server: ${e.message}", e)
        } finally {
            server = null
            _isRunning.value = false
            _connectedClients.value = 0
        }
    }
    
    /**
     * Convert CartDisplayData (from POS) to CustomerDisplayDetails (for display)
     */
    private fun convertCartDisplayDataToCustomerDisplayDetails(cartData: com.retail.dolphincfd.ui.screens.CartDisplayData): CustomerDisplayDetails {
        Log.d(TAG, "Converting CartDisplayData: ${cartData.cartItems.size} items, subtotal=${cartData.subtotal}, total=${cartData.total}")
        
        val totalQuantity = cartData.cartItems.sumOf { it.quantity }
        
        val convertedItems = cartData.cartItems.mapIndexed { index, item ->
            var itemPrice = when {
                item.price > 0 -> item.price
                item.selectedPrice > 0 -> item.selectedPrice
                cartData.isCashSelected && item.cashPrice > 0 -> item.cashPrice
                !cartData.isCashSelected && item.cardPrice > 0 -> item.cardPrice
                item.cashPrice > 0 -> item.cashPrice
                item.cardPrice > 0 -> item.cardPrice
                else -> 0.0
            }
            
            if (item.discountValue != null && item.discountValue > 0) {
                when (item.discountType) {
                    "PERCENTAGE" -> {
                        itemPrice = itemPrice * (1 - item.discountValue / 100.0)
                    }
                    "AMOUNT" -> {
                        itemPrice = itemPrice - item.discountValue
                    }
                }
            }
            
            if (itemPrice <= 0 && cartData.subtotal > 0 && totalQuantity > 0) {
                itemPrice = cartData.subtotal / totalQuantity
            }
            
            val itemTotal = if (itemPrice > 0 && item.quantity > 0) {
                itemPrice * item.quantity
            } else {
                0.0
            }
            
            com.retail.dolphincfd.data.CartItem(
                name = item.name ?: "Unknown",
                quantity = item.quantity,
                price = itemPrice.coerceAtLeast(0.0),
                total = itemTotal.coerceAtLeast(0.0),
                imageUrl = item.imageUrl
            )
        }
        
        val totalDiscount = cartData.orderDiscountTotal + cartData.cashDiscountTotal
        val status = when {
            cartData.cartItems.isEmpty() -> com.retail.dolphincfd.data.DisplayStatus.WELCOME_SCREEN.name
            else -> com.retail.dolphincfd.data.DisplayStatus.CHECKOUT_SCREEN.name
        }
        
        return CustomerDisplayDetails(
            cartItems = convertedItems,
            subtotal = cartData.subtotal,
            tax = cartData.tax,
            discount = totalDiscount,
            orderDiscount = cartData.orderDiscountTotal,
            cashDiscount = cartData.cashDiscountTotal,
            total = cartData.total,
            status = status
        )
    }
    
    companion object {
        private const val TAG = "WebSocketServerService"
    }
}

