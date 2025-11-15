package com.retail.dolphincfd.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.retail.dolphincfd.data.ConfigRepository
import com.retail.dolphincfd.data.ConnectionStatus
import com.retail.dolphincfd.data.CustomerDisplayDetails
import com.retail.dolphincfd.network.WebSocketService
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DisplayViewModel(application: Application) : AndroidViewModel(application) {
    private val configRepository = ConfigRepository(application)
    private val webSocketService = WebSocketService()
    
    val demoMode: StateFlow<Boolean> = configRepository.demoMode.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )
    val connectionStatus: StateFlow<ConnectionStatus> = webSocketService.connectionStatus
    val displayDetails: StateFlow<CustomerDisplayDetails?> = webSocketService.displayDetails
    
    init {
        // Auto-connect to localhost for same-device setup
        // This allows POS and CFD to run on the same tablet
        viewModelScope.launch {
            demoMode.collect { enabled ->
                if (enabled) {
                    webSocketService.disconnect()
                    startDemoMode()
                } else {
                    stopDemoMode()
                    // Auto-connect to localhost when demo mode is disabled
                    connectToLocalhost()
                }
            }
        }
        
        // Initial connection attempt to localhost
        viewModelScope.launch {
            if (!demoMode.value) {
                connectToLocalhost()
            }
        }
    }
    
    /**
     * Connect to localhost (127.0.0.1) for same-device setup
     * This is the recommended approach when POS and CFD run on the same tablet
     */
    private fun connectToLocalhost() {
        android.util.Log.d("DisplayViewModel", "Connecting to localhost...")
        webSocketService.connect("127.0.0.1")
    }
    
    /**
     * Force reconnect to localhost (useful for debugging)
     */
    fun reconnect() {
        android.util.Log.d("DisplayViewModel", "Force reconnecting...")
        webSocketService.disconnect()
        viewModelScope.launch {
            delay(500)
            connectToLocalhost()
        }
    }
    
    /**
     * Connect to a specific IP address
     * Use this for remote POS connections or custom IP setup
     */
    fun connect(ip: String) {
        webSocketService.connect(ip)
    }
    
    fun disconnect() {
        webSocketService.disconnect()
    }
    
    fun setDemoMode(enabled: Boolean) {
        viewModelScope.launch {
            configRepository.setDemoMode(enabled)
        }
    }
    
    private var demoJob: kotlinx.coroutines.Job? = null
    
    private fun startDemoMode() {
        demoJob?.cancel()
        demoJob = viewModelScope.launch {
            val demoSequence = listOf(
                CustomerDisplayDetails(
                    status = "WELCOME_SCREEN",
                    storeLogoUrl = null,
                    promotionImageUrl = null
                ),
                CustomerDisplayDetails(
                    cartItems = listOf(
                        com.retail.dolphincfd.data.CartItem("Coffee", 2, 4.50, 9.00),
                        com.retail.dolphincfd.data.CartItem("Sandwich", 1, 8.99, 8.99)
                    ),
                    subtotal = 17.99,
                    tax = 1.44,
                    discount = 0.0,
                    total = 19.43,
                    status = "CHECKOUT_SCREEN"
                ),
                CustomerDisplayDetails(
                    cartItems = listOf(
                        com.retail.dolphincfd.data.CartItem("Coffee", 2, 4.50, 9.00),
                        com.retail.dolphincfd.data.CartItem("Sandwich", 1, 8.99, 8.99)
                    ),
                    subtotal = 17.99,
                    tax = 1.44,
                    discount = 0.0,
                    total = 19.43,
                    amountTendered = 20.00,
                    changeDue = 0.57,
                    paymentMethod = "CARD",
                    status = "CARD_APPROVED_SCREEN"
                ),
                CustomerDisplayDetails(
                    total = 19.43,
                    loyaltyPointsEarned = 19,
                    status = "THANK_YOU_SCREEN"
                )
            )
            
            var index = 0
            while (demoMode.value) {
                webSocketService.setDisplayDetails(demoSequence[index])
                delay(3000)
                index = (index + 1) % demoSequence.size
            }
        }
    }
    
    private fun stopDemoMode() {
        demoJob?.cancel()
        demoJob = null
    }
    
    override fun onCleared() {
        super.onCleared()
        webSocketService.disconnect()
        demoJob?.cancel()
    }
}

