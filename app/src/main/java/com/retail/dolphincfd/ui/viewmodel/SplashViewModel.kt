package com.retail.dolphincfd.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SplashViewModel(application: Application) : AndroidViewModel(application) {
    private val _currentTime = MutableStateFlow(getCurrentTime())
    val currentTime: StateFlow<String> = _currentTime.asStateFlow()
    
    private val _currentDate = MutableStateFlow(getCurrentDate())
    val currentDate: StateFlow<String> = _currentDate.asStateFlow()
    
    init {
        // Update time and date every minute
        viewModelScope.launch {
            while (true) {
                delay(60000) // Update every minute
                _currentTime.value = getCurrentTime()
                _currentDate.value = getCurrentDate()
            }
        }
    }
    
    private fun getCurrentTime(): String {
        val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
        return timeFormat.format(Date())
    }
    
    private fun getCurrentDate(): String {
        val dateFormat = SimpleDateFormat("EEEE, dd MMM yyyy", Locale.getDefault())
        return dateFormat.format(Date())
    }
}

