package com.retail.dolphincfd.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "pos_config")

class ConfigRepository(private val context: Context) {
    private val posIpKey = stringPreferencesKey("pos_ip")
    private val demoModeKey = stringPreferencesKey("demo_mode")
    
    val posIp: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[posIpKey]
    }
    
    val demoMode: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[demoModeKey] == "true"
    }
    
    suspend fun savePosIp(ip: String) {
        context.dataStore.edit { preferences ->
            preferences[posIpKey] = ip
        }
    }
    
    suspend fun setDemoMode(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[demoModeKey] = if (enabled) "true" else "false"
        }
    }
}

