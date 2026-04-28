package com.example.glareshield.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "glareshield_preferences")

class PreferencesRepository(private val context: Context) {
    companion object {
        private object PreferenceKeys {
            val USER_UID = stringPreferencesKey("user_uid")
            val USER_EMAIL = stringPreferencesKey("user_email")
            val USER_NAME = stringPreferencesKey("user_name")
            val VEHICLE_MODEL = stringPreferencesKey("vehicle_model")
            val VEHICLE_NUMBER = stringPreferencesKey("vehicle_number")
            val VIN = stringPreferencesKey("vin")
            val BLUETOOTH_MAC = stringPreferencesKey("bluetooth_mac")
            val AUTO_RECONNECT = booleanPreferencesKey("auto_reconnect")
            val DARK_MODE = booleanPreferencesKey("dark_mode")
            val VOICE_ASSISTANT_ENABLED = booleanPreferencesKey("voice_assistant_enabled")
        }
    }

    val userUid: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[PreferenceKeys.USER_UID] ?: ""
    }

    val userEmail: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[PreferenceKeys.USER_EMAIL] ?: ""
    }

    val userName: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[PreferenceKeys.USER_NAME] ?: ""
    }

    val vehicleModel: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[PreferenceKeys.VEHICLE_MODEL] ?: ""
    }

    val vehicleNumber: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[PreferenceKeys.VEHICLE_NUMBER] ?: ""
    }

    val vin: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[PreferenceKeys.VIN] ?: ""
    }

    val bluetoothMac: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[PreferenceKeys.BLUETOOTH_MAC] ?: ""
    }

    val autoReconnect: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[PreferenceKeys.AUTO_RECONNECT] ?: false
    }

    val darkMode: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[PreferenceKeys.DARK_MODE] ?: true
    }

    val voiceAssistantEnabled: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[PreferenceKeys.VOICE_ASSISTANT_ENABLED] ?: false
    }

    suspend fun saveUserData(uid: String, email: String, name: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferenceKeys.USER_UID] = uid
            preferences[PreferenceKeys.USER_EMAIL] = email
            preferences[PreferenceKeys.USER_NAME] = name
        }
    }

    suspend fun saveVehicleData(model: String, number: String, vin: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferenceKeys.VEHICLE_MODEL] = model
            preferences[PreferenceKeys.VEHICLE_NUMBER] = number
            preferences[PreferenceKeys.VIN] = vin
        }
    }

    suspend fun saveBluetoothMac(mac: String) {
        context.dataStore.edit { preferences ->
            preferences[PreferenceKeys.BLUETOOTH_MAC] = mac
        }
    }

    suspend fun setAutoReconnect(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferenceKeys.AUTO_RECONNECT] = enabled
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferenceKeys.DARK_MODE] = enabled
        }
    }

    suspend fun setVoiceAssistantEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferenceKeys.VOICE_ASSISTANT_ENABLED] = enabled
        }
    }

    suspend fun clearUserData() {
        context.dataStore.edit { preferences ->
            preferences[PreferenceKeys.USER_UID] = ""
            preferences[PreferenceKeys.USER_EMAIL] = ""
            preferences[PreferenceKeys.USER_NAME] = ""
            preferences[PreferenceKeys.VEHICLE_MODEL] = ""
            preferences[PreferenceKeys.VEHICLE_NUMBER] = ""
            preferences[PreferenceKeys.VIN] = ""
        }
    }
}
