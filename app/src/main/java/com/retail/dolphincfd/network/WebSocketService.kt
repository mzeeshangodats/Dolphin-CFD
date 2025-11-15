package com.retail.dolphincfd.network

import android.util.Log
import com.google.gson.Gson
import com.retail.dolphincfd.data.ConnectionStatus
import com.retail.dolphincfd.data.CustomerDisplayDetails
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.util.concurrent.TimeUnit

class WebSocketService {
    private val gson = Gson()
    private val client = OkHttpClient.Builder()
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .build()
    
    private var webSocket: WebSocket? = null
    private var reconnectJob: Job? = null
    private var reconnectAttempts = 0
    private val maxReconnectAttempts = 10
    private val baseReconnectDelay = 1000L // 1 second
    
    private val _connectionStatus = MutableStateFlow<ConnectionStatus>(ConnectionStatus.DISCONNECTED)
    val connectionStatus: StateFlow<ConnectionStatus> = _connectionStatus.asStateFlow()
    
    private val _displayDetails = MutableStateFlow<CustomerDisplayDetails?>(null)
    val displayDetails: StateFlow<CustomerDisplayDetails?> = _displayDetails.asStateFlow()
    
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    
    fun connect(posIp: String) {
        Log.d(TAG, "connect() called with IP: $posIp, current status: ${_connectionStatus.value}")
        
        // If already connected, don't reconnect
        if (_connectionStatus.value == ConnectionStatus.CONNECTED) {
            Log.d(TAG, "Already connected, skipping")
            return
        }
        
        // If connecting, disconnect first to allow fresh connection
        if (_connectionStatus.value == ConnectionStatus.CONNECTING) {
            Log.d(TAG, "Connection in progress, disconnecting first")
            disconnect()
        }
        
        reconnectAttempts = 0
        connectInternal(posIp)
    }
    
    private fun connectInternal(posIp: String) {
        // Use port 8080 for customer-display endpoint (as per POS server)
        val url = "ws://$posIp:8080/customer-display"
        Log.d(TAG, "Connecting to WebSocket: $url")
        
        _connectionStatus.value = ConnectionStatus.CONNECTING
        
        val request = Request.Builder()
            .url(url)
            .build()
        
        webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                Log.d(TAG, "WebSocket connected successfully! Response: ${response.code}")
                _connectionStatus.value = ConnectionStatus.CONNECTED
                reconnectAttempts = 0
            }
            
            override fun onMessage(webSocket: WebSocket, text: String) {
                Log.d(TAG, "Received message (${text.length} chars): $text")
                try {
                    // Check if it's CartDisplayData format (has isCashSelected field)
                    val details = if (text.contains("isCashSelected")) {
                        Log.d(TAG, "Detected CartDisplayData format, converting...")
                        val cartData = gson.fromJson(text, com.retail.dolphincfd.ui.screens.CartDisplayData::class.java)
                        Log.d(TAG, "Parsed CartDisplayData: ${cartData.cartItems.size} items, subtotal=${cartData.subtotal}")
                        convertCartDisplayDataToCustomerDisplayDetails(cartData)
                    } else {
                        // Try to parse as CustomerDisplayDetails
                        Log.d(TAG, "Parsing as CustomerDisplayDetails...")
                        gson.fromJson(text, CustomerDisplayDetails::class.java)
                    }
                    
                    Log.d(TAG, "Parsed successfully: status=${details.status}, items=${details.cartItems.size}, total=${details.total}")
                    if (details.cartItems.isNotEmpty()) {
                        Log.d(TAG, "First item: ${details.cartItems[0].name}, price=${details.cartItems[0].price}, total=${details.cartItems[0].total}")
                    }
                    _displayDetails.value = details
                } catch (e: Exception) {
                    Log.e(TAG, "Error parsing message: ${e.message}", e)
                    Log.e(TAG, "Message content: $text")
                    e.printStackTrace()
                }
            }
            
            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                Log.e(TAG, "WebSocket failure: ${t.message}", t)
                if (response != null) {
                    Log.e(TAG, "Response code: ${response.code}, message: ${response.message}")
                }
                _connectionStatus.value = ConnectionStatus.FAILED
                scheduleReconnect(posIp)
            }
            
            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                Log.d(TAG, "WebSocket closing: $code - $reason")
                webSocket.close(1000, null)
            }
            
            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                Log.d(TAG, "WebSocket closed: $code - $reason")
                _connectionStatus.value = ConnectionStatus.DISCONNECTED
            }
        })
    }
    
    private fun scheduleReconnect(posIp: String) {
        if (reconnectAttempts >= maxReconnectAttempts) {
            Log.e(TAG, "Max reconnect attempts reached")
            return
        }
        
        reconnectJob?.cancel()
        reconnectJob = scope.launch {
            val delay = baseReconnectDelay * (1 shl reconnectAttempts).coerceAtMost(60) // Exponential backoff, max 60s
            reconnectAttempts++
            Log.d(TAG, "Scheduling reconnect attempt $reconnectAttempts in ${delay}ms")
            delay(delay)
            connectInternal(posIp)
        }
    }
    
    fun disconnect() {
        reconnectJob?.cancel()
        reconnectJob = null
        webSocket?.close(1000, "Manual disconnect")
        webSocket = null
        _connectionStatus.value = ConnectionStatus.DISCONNECTED
        _displayDetails.value = null
    }
    
    fun testConnection(posIp: String, callback: (Boolean) -> Unit) {
        scope.launch {
            val url = "ws://$posIp:8080/customer-display"
            val testRequest = Request.Builder().url(url).build()
            var testSocket: WebSocket? = null
            
            testSocket = client.newWebSocket(testRequest, object : WebSocketListener() {
                override fun onOpen(webSocket: WebSocket, response: Response) {
                    callback(true)
                    webSocket.close(1000, "Test connection")
                }
                
                override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                    callback(false)
                }
            })
            
            delay(5000) // Timeout after 5 seconds
            testSocket?.close(1000, "Test timeout")
            callback(false)
        }
    }
    
    // For demo mode - allows setting display details directly
    fun setDisplayDetails(details: CustomerDisplayDetails?) {
        _displayDetails.value = details
    }
    
    /**
     * Convert CartDisplayData (from POS) to CustomerDisplayDetails (for display)
     */
    private fun convertCartDisplayDataToCustomerDisplayDetails(cartData: com.retail.dolphincfd.ui.screens.CartDisplayData): CustomerDisplayDetails {
        Log.d(TAG, "Converting CartDisplayData: ${cartData.cartItems.size} items, subtotal=${cartData.subtotal}, total=${cartData.total}")
        
        // Calculate total quantity for proportional distribution if needed
        val totalQuantity = cartData.cartItems.sumOf { it.quantity }
        
        // Convert CartItem from standalone format to CustomerDisplayDetails format
        val convertedItems = cartData.cartItems.mapIndexed { index, item ->
            Log.d(TAG, "Processing item[$index]: name=${item.name}, qty=${item.quantity}")
            Log.d(TAG, "Price fields: price=${item.price}, selectedPrice=${item.selectedPrice}, cardPrice=${item.cardPrice}, cashPrice=${item.cashPrice}")
            
            // Determine the price to use - check all possible price fields in priority order
            var itemPrice = when {
                item.price > 0 -> item.price  // Direct price field (highest priority)
                item.selectedPrice > 0 -> item.selectedPrice
                cartData.isCashSelected && item.cashPrice > 0 -> item.cashPrice
                !cartData.isCashSelected && item.cardPrice > 0 -> item.cardPrice
                item.cashPrice > 0 -> item.cashPrice
                item.cardPrice > 0 -> item.cardPrice
                else -> 0.0
            }
            
            // Apply discount if present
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
            
            // If price is still 0, calculate from subtotal proportionally
            if (itemPrice <= 0 && cartData.subtotal > 0 && totalQuantity > 0) {
                // Calculate average price per unit based on subtotal
                // This is a fallback when individual prices aren't provided
                itemPrice = cartData.subtotal / totalQuantity
                Log.d(TAG, "Price was 0, calculated from subtotal: subtotal=${cartData.subtotal}, totalQty=$totalQuantity, calculatedPrice=$itemPrice")
            }
            
            // Calculate total - use price * quantity
            var itemTotal = if (itemPrice > 0 && item.quantity > 0) {
                itemPrice * item.quantity
            } else {
                0.0
            }
            
            // Final validation - ensure we have valid values
            val finalPrice = if (itemPrice < 0) 0.0 else itemPrice
            val finalTotal = if (itemTotal < 0) 0.0 else itemTotal
            
            // Double-check: if we still have 0 price but have subtotal, force a calculation
            val finalPriceToUse = if (finalPrice <= 0 && cartData.subtotal > 0 && totalQuantity > 0) {
                cartData.subtotal / totalQuantity
            } else {
                finalPrice
            }
            
            val finalTotalToUse = if (finalTotal <= 0 && finalPriceToUse > 0 && item.quantity > 0) {
                finalPriceToUse * item.quantity
            } else {
                finalTotal
            }
            
            Log.d(TAG, "Converted item: ${item.name}, finalPrice=$finalPriceToUse, qty=${item.quantity}, total=$finalTotalToUse")
            
            com.retail.dolphincfd.data.CartItem(
                name = item.name ?: "Unknown",
                quantity = item.quantity,
                price = finalPriceToUse,
                total = finalTotalToUse,
                imageUrl = item.imageUrl
            )
        }
        
        // Calculate total discount from:
        // 1. Order-level discount (orderDiscountTotal)
        // 2. Cash discount if applicable (cashDiscountTotal)
        // Note: Product-level discounts are applied to item prices, not included in total discount
        val totalDiscount = cartData.orderDiscountTotal + cartData.cashDiscountTotal
        
        Log.d(TAG, "Discount calculation: orderDiscountTotal=${cartData.orderDiscountTotal}, cashDiscountTotal=${cartData.cashDiscountTotal}, totalDiscount=$totalDiscount")
        
        // Determine status based on cart state
        val status = when {
            cartData.cartItems.isEmpty() -> com.retail.dolphincfd.data.DisplayStatus.WELCOME_SCREEN.name
            else -> com.retail.dolphincfd.data.DisplayStatus.CHECKOUT_SCREEN.name
        }
        
        return CustomerDisplayDetails(
            cartItems = convertedItems,
            subtotal = cartData.subtotal,
            tax = cartData.tax,
            discount = totalDiscount, // Total for backward compatibility
            orderDiscount = cartData.orderDiscountTotal,
            cashDiscount = cartData.cashDiscountTotal,
            total = cartData.total,
            status = status
        )
    }
    
    companion object {
        private const val TAG = "WebSocketService"
    }
}

