package com.retail.dolphincfd.debug

import android.util.Log
import com.google.gson.Gson
import com.retail.dolphincfd.data.CartItem
import com.retail.dolphincfd.data.CustomerDisplayDetails
import com.retail.dolphincfd.data.DisplayStatus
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

/**
 * Mock WebSocket server for testing and preview purposes.
 * This simulates a POS system sending checkout updates.
 */
class MockWebSocketServer {
    private val gson = Gson()
    private val client = OkHttpClient.Builder()
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .build()
    
    private var webSocket: WebSocket? = null
    private var simulationJob: Job? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    
    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()
    
    fun startMockServer(port: Int = 9876, onMessage: (String) -> Unit) {
        // Note: This is a simplified mock. In a real scenario, you'd need an actual
        // WebSocket server. For Android testing, you can use a local server library
        // or test against a real server. This demonstrates the concept.
        
        Log.d(TAG, "Mock WebSocket server started on port $port")
        _isConnected.value = true
        
        // Simulate sending messages
        simulationJob = scope.launch {
            val demoSequence = listOf(
                CustomerDisplayDetails(
                    status = DisplayStatus.WELCOME_SCREEN.name,
                    storeLogoUrl = null,
                    promotionImageUrl = null
                ),
                CustomerDisplayDetails(
                    cartItems = listOf(
                        CartItem("Coffee", 2, 4.50, 9.00),
                        CartItem("Sandwich", 1, 8.99, 8.99),
                        CartItem("Cookie", 3, 1.50, 4.50)
                    ),
                    subtotal = 22.49,
                    tax = 1.80,
                    discount = 0.0,
                    total = 24.29,
                    status = DisplayStatus.CHECKOUT_SCREEN.name
                ),
                CustomerDisplayDetails(
                    cartItems = listOf(
                        CartItem("Coffee", 2, 4.50, 9.00),
                        CartItem("Sandwich", 1, 8.99, 8.99),
                        CartItem("Cookie", 3, 1.50, 4.50)
                    ),
                    subtotal = 22.49,
                    tax = 1.80,
                    discount = 0.0,
                    total = 24.29,
                    amountTendered = 25.00,
                    changeDue = 0.71,
                    paymentMethod = "CARD",
                    status = DisplayStatus.CARD_APPROVED_SCREEN.name
                ),
                CustomerDisplayDetails(
                    total = 24.29,
                    loyaltyPointsEarned = 24,
                    status = DisplayStatus.THANK_YOU_SCREEN.name
                )
            )
            
            var index = 0
            while (_isConnected.value) {
                val message = gson.toJson(demoSequence[index])
                onMessage(message)
                delay(4000) // Send update every 4 seconds
                index = (index + 1) % demoSequence.size
            }
        }
    }
    
    fun stop() {
        _isConnected.value = false
        simulationJob?.cancel()
        webSocket?.close(1000, "Mock server stopped")
        webSocket = null
        Log.d(TAG, "Mock WebSocket server stopped")
    }
    
    companion object {
        private const val TAG = "MockWebSocketServer"
    }
}

