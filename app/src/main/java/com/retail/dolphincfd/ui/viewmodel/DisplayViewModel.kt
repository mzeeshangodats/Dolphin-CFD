package com.retail.dolphincfd.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.retail.dolphincfd.data.ConfigRepository
import com.retail.dolphincfd.data.ConnectionStatus
import com.retail.dolphincfd.data.CustomerDisplayDetails
import com.retail.dolphincfd.network.WebSocketService
import com.retail.dolphincfd.network.WebSocketServerService
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DisplayViewModel(application: Application) : AndroidViewModel(application) {
    private val configRepository = ConfigRepository(application)
    private val webSocketService = WebSocketService()
    
    // WebSocket server that runs on the CFD device (port 8080)
    private val webSocketServer = WebSocketServerService { details ->
        // When POS sends data to the server, update display details
        webSocketService.setDisplayDetails(details)
    }
    
    val demoMode: StateFlow<Boolean> = configRepository.demoMode.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )
    
    val posIp: StateFlow<String?> = configRepository.posIp.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )
    
    val connectionStatus: StateFlow<ConnectionStatus> = webSocketService.connectionStatus
    val displayDetails: StateFlow<CustomerDisplayDetails?> = webSocketService.displayDetails
    val serverRunning: StateFlow<Boolean> = webSocketServer.isRunning
    val connectedClients: StateFlow<Int> = webSocketServer.connectedClients
    
    init {
        // Start WebSocket server on port 8080 so POS can connect to CFD
        webSocketServer.start()
        android.util.Log.d("DisplayViewModel", "WebSocket server started on port 8080")
        
        // Set default POS IP if none is configured
        viewModelScope.launch {
            val currentIp = posIp.value
            if (currentIp.isNullOrBlank()) {
                savePosIp("192.168.18.90")
            }
        }
        
        // Only connect when demo mode is off and POS IP is configured
        viewModelScope.launch {
            combine(demoMode, posIp) { demo, ip -> demo to ip }
                .collect { (enabled, ip) ->
                    if (enabled) {
                        webSocketService.disconnect()
                        startDemoMode()
                    } else {
                        stopDemoMode()
                        // Only connect if POS IP is configured
                        ip?.takeIf { it.isNotBlank() }?.let { configuredIp ->
                            connectToPos(configuredIp)
                        }
                    }
                }
        }
    }
    
    /**
     * Connect to POS at the specified IP address
     */
    private fun connectToPos(ip: String) {
        android.util.Log.d("DisplayViewModel", "Connecting to POS at $ip...")
        webSocketService.connect(ip)
    }
    
    /**
     * Force reconnect to the configured POS IP
     */
    fun reconnect() {
        val currentIp = posIp.value
        if (currentIp.isNullOrBlank()) {
            android.util.Log.w("DisplayViewModel", "Cannot reconnect: no POS IP configured")
            return
        }
        android.util.Log.d("DisplayViewModel", "Force reconnecting to $currentIp...")
        webSocketService.disconnect()
        viewModelScope.launch {
            delay(500)
            connectToPos(currentIp)
        }
    }
    
    /**
     * Save POS IP and connect
     */
    fun savePosIp(ip: String) {
        viewModelScope.launch {
            configRepository.savePosIp(ip)
            // Connection will happen automatically via the combine flow
        }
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
        webSocketServer.stop()
        demoJob?.cancel()
    }
}

