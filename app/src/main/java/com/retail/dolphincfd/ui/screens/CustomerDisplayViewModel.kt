package com.retail.dolphincfd.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CustomerDisplayViewModel  : ViewModel() {

    private var client: CustomerDisplayClient? = null
    private val gson = Gson()

    // Store the POS device IP address (get from SharedPreferences or user input)
    private var serverIp: String = "" // Set this from your settings

    private val _connectionState = MutableStateFlow<CustomerDisplayClient.ConnectionState>(
        CustomerDisplayClient.ConnectionState.Disconnected
    )
    val connectionState: StateFlow<CustomerDisplayClient.ConnectionState> = _connectionState.asStateFlow()

    private val _cartData = MutableStateFlow<CartDisplayData?>(null)
    val cartData: StateFlow<CartDisplayData?> = _cartData.asStateFlow()

    /**
     * Initialize connection with POS device IP address
     */
    fun connect(ipAddress: String) {
        serverIp = ipAddress
        viewModelScope.launch {
            try {
                client = CustomerDisplayClient(gson, serverIp, 8080)

                // Observe connection state
                launch {
                    client?.connectionState?.collect { state ->
                        _connectionState.value = state
                    }
                }

                // Observe cart data updates
                launch {
                    client?.cartData?.collect { data ->
                        _cartData.value = data
                    }
                }

                client?.connect()
            } catch (e: Exception) {
                _connectionState.value = CustomerDisplayClient.ConnectionState.Disconnected
            }
        }
    }

    fun disconnect() {
        client?.disconnect()
        client = null
        _connectionState.value = CustomerDisplayClient.ConnectionState.Disconnected
        _cartData.value = null
    }

    override fun onCleared() {
        super.onCleared()
        disconnect()
    }
}