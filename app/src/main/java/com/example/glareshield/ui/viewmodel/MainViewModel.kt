package com.example.glareshield.ui.viewmodel

import android.bluetooth.BluetoothDevice
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.glareshield.data.models.SensorData
import com.example.glareshield.data.models.Service
import com.example.glareshield.data.models.ServiceHistory
import com.example.glareshield.data.models.User
import com.example.glareshield.data.repositories.AuthRepository
import com.example.glareshield.data.repositories.BluetoothRepository
import com.example.glareshield.data.repositories.SensorRepository
import com.example.glareshield.data.repositories.ServiceRepository
import com.example.glareshield.data.preferences.PreferencesRepository
import com.example.glareshield.di.RepositoryProvider
import com.example.glareshield.ui.navigation.Screen
import com.example.glareshield.service.VoiceAssistantState
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import android.util.Log
import kotlinx.coroutines.delay

class MainViewModel : ViewModel() {
    private val authRepository: AuthRepository by lazy { RepositoryProvider.getAuthRepository() }
    private val preferencesRepository: PreferencesRepository by lazy { RepositoryProvider.getPreferencesRepository() }
    private val sensorRepository: SensorRepository by lazy { RepositoryProvider.getSensorRepository() }
    private val bluetoothRepository: BluetoothRepository by lazy { RepositoryProvider.getBluetoothRepository() }
    private val serviceRepository: ServiceRepository by lazy { RepositoryProvider.getServiceRepository() }

    // UI State
    var isHighBeamOn by mutableStateOf(false)
    var isLowBeamOn by mutableStateOf(false)
    var isFogLightOn by mutableStateOf(false)
    var isConnected by mutableStateOf(false)
    var bluetoothStatus by mutableStateOf("Disconnected")
    var connectedDeviceName by mutableStateOf("Not Connected")
    var lightConditionText by mutableStateOf("Waiting for light data...")
    var pairedDevices by mutableStateOf<List<BluetoothDevice>>(emptyList())
    var bluetoothMacAddress by mutableStateOf("")
    var autoReconnectEnabled by mutableStateOf(false)
    var vehicleName by mutableStateOf("Unknown Vehicle")
    var vehicleNumber by mutableStateOf("N/A")
    var vehicleModel by mutableStateOf("")
    var vin by mutableStateOf("")

    // Sensor Data
    var lightIntensity by mutableStateOf(0)
    var fogLevel by mutableStateOf(0)
    var batteryVoltage by mutableStateOf(12.6f)

    // User Data
    var currentUser by mutableStateOf<User?>(null)
    var userName by mutableStateOf("")
    var userEmail by mutableStateOf("")

    // Theme
    var isDarkMode by mutableStateOf(true)
    
    // Voice Assistant
    var isVoiceAssistantEnabled by mutableStateOf(false)
    private var hasAttemptedStartupAutoReconnect = false
    private var userInitiatedDisconnect = false
    private var autoReconnectInProgress = false

    // Services
    var availableServices by mutableStateOf<List<Service>>(emptyList())
    var serviceHistory by mutableStateOf<List<ServiceHistory>>(emptyList())

    // Auth State
    var isLoggedIn by mutableStateOf(authRepository.isUserLoggedIn())
    var authLoading by mutableStateOf(false)
    var authError by mutableStateOf("")

    init {
        viewModelScope.launch {
            authRepository.authState.collectLatest { loggedIn ->
                isLoggedIn = loggedIn
                if (loggedIn) {
                    loadCurrentUser()
                    loadServices()
                }
            }
        }
        loadUserPreferences()
        refreshPairedDevices()
        startSensorDataCollection()
        startBluetoothMessageCollection()
        startConnectionHealthMonitor()
    }

    fun refreshPairedDevices() {
        try {
            val devices = bluetoothRepository.getPairedDevices()
            if (devices != null) {
                pairedDevices = devices
                if (pairedDevices.isEmpty()) {
                    bluetoothStatus = "No paired Bluetooth devices found"
                }
            } else {
                bluetoothStatus = "Bluetooth permission required"
            }
        } catch (e: Exception) {
            Log.e("MainViewModel", "Error refreshing devices", e)
            bluetoothStatus = "Error: ${e.message}"
        }
    }

    fun connectToEsp32(macAddress: String, isAutoReconnectAttempt: Boolean = false) {
        viewModelScope.launch {
            val mac = macAddress.trim()
            if (mac.isBlank()) {
                bluetoothStatus = "Hardware address is empty"
                if (isAutoReconnectAttempt) {
                    autoReconnectInProgress = false
                }
                return@launch
            }

            if (!isAutoReconnectAttempt) {
                userInitiatedDisconnect = false
            }
            updateBluetoothMacAddress(mac)
            bluetoothStatus = "Connecting..."
            val result = bluetoothRepository.connectToDevice(mac)
            if (result.isSuccess) {
                isConnected = true
                userInitiatedDisconnect = false
                autoReconnectInProgress = false
                val matchedDevice = pairedDevices.firstOrNull { it.address == mac }
                connectedDeviceName = matchedDevice?.name ?: mac
                bluetoothStatus = "Connected to $connectedDeviceName"
            } else {
                isConnected = false
                autoReconnectInProgress = false
                connectedDeviceName = "Not Connected"
                bluetoothStatus = result.exceptionOrNull()?.message ?: "Connection failed"
            }
        }
    }

    fun connectToFirstEsp32Device() {
        refreshPairedDevices()
        val espDevice = pairedDevices.firstOrNull { (it.name ?: "").contains("ESP32", ignoreCase = true) }
        if (espDevice != null) {
            connectToEsp32(espDevice.address)
        } else {
            bluetoothStatus = "No paired ESP32 device found"
        }
    }

    fun disconnectEsp32() {
        viewModelScope.launch {
            userInitiatedDisconnect = true
            val result = bluetoothRepository.disconnect()
            if (result.isSuccess) {
                isConnected = false
                connectedDeviceName = "Not Connected"
                bluetoothStatus = "Disconnected"
            } else {
                bluetoothStatus = result.exceptionOrNull()?.message ?: "Disconnect failed"
            }
        }
    }

    private fun attemptStartupAutoReconnectIfNeeded() {
        if (hasAttemptedStartupAutoReconnect || isConnected || !autoReconnectEnabled || autoReconnectInProgress) return

        val mac = bluetoothMacAddress.trim()
        if (mac.isBlank()) {
            bluetoothStatus = "Auto reconnect is enabled, but no saved device address"
            return
        }

        hasAttemptedStartupAutoReconnect = true
        autoReconnectInProgress = true
        bluetoothStatus = "Auto reconnecting to saved device..."
        connectToEsp32(mac, isAutoReconnectAttempt = true)
    }

    private fun attemptUnexpectedDisconnectReconnect() {
        if (!autoReconnectEnabled || userInitiatedDisconnect || autoReconnectInProgress || isConnected) return

        val mac = bluetoothMacAddress.trim()
        if (mac.isBlank()) {
            bluetoothStatus = "Connection lost. No saved device for auto reconnect"
            return
        }

        autoReconnectInProgress = true
        bluetoothStatus = "Connection lost. Attempting auto reconnect..."
        connectToEsp32(mac, isAutoReconnectAttempt = true)
    }

    private fun startConnectionHealthMonitor() {
        viewModelScope.launch {
            while (true) {
                val repositoryConnected = bluetoothRepository.isConnected()

                if (isConnected && !repositoryConnected) {
                    isConnected = false
                    connectedDeviceName = "Not Connected"
                    if (!userInitiatedDisconnect) {
                        attemptUnexpectedDisconnectReconnect()
                    }
                }

                if (!isConnected && repositoryConnected) {
                    isConnected = true
                }

                delay(1200)
            }
        }
    }

    private fun loadUserPreferences() {
        viewModelScope.launch {
            preferencesRepository.userName.collectLatest { userName = it }
        }
        viewModelScope.launch {
            preferencesRepository.userEmail.collectLatest { userEmail = it }
        }
        viewModelScope.launch {
            preferencesRepository.vehicleModel.collectLatest { vehicleModel = it }
        }
        viewModelScope.launch {
            preferencesRepository.vehicleNumber.collectLatest { vehicleNumber = it }
        }
        viewModelScope.launch {
            preferencesRepository.vin.collectLatest { vin = it }
        }
        viewModelScope.launch {
            preferencesRepository.darkMode.collectLatest { isDarkMode = it }
        }
        viewModelScope.launch {
            preferencesRepository.voiceAssistantEnabled.collectLatest { isVoiceAssistantEnabled = it }
        }
        viewModelScope.launch {
            preferencesRepository.bluetoothMac.collectLatest {
                bluetoothMacAddress = it
                attemptStartupAutoReconnectIfNeeded()
            }
        }
        viewModelScope.launch {
            preferencesRepository.autoReconnect.collectLatest {
                autoReconnectEnabled = it
                attemptStartupAutoReconnectIfNeeded()
            }
        }
    }

    private fun startSensorDataCollection() {
        viewModelScope.launch {
            try {
                sensorRepository.getSensorDataStream().collectLatest { sensorData ->
                    updateSensorData(sensorData)
                }
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error collecting sensor data: ${e.message}")
            }
        }
    }

    private fun updateSensorData(sensorData: SensorData) {
        lightIntensity = sensorData.lightIntensity.toInt()
        fogLevel = sensorData.fogLevel.toInt()
        batteryVoltage = sensorData.batteryVoltage
        
        // Only update from sensorData if hardware is actually connected
        if (bluetoothRepository.isConnected()) {
            isHighBeamOn = sensorData.isHighBeamOn
            isLowBeamOn = sensorData.isLowBeamOn
            isFogLightOn = sensorData.isFogLightOn
        }
    }

    private fun startBluetoothMessageCollection() {
        viewModelScope.launch {
            sensorRepository.latestBluetoothMessage.collectLatest { raw ->
                val incoming = raw.trim().uppercase()
                when {
                    incoming.contains("DARK") -> {
                        lightConditionText = "Low Light"
                    }
                    incoming.contains("BRIGHT") -> {
                        lightConditionText = "Bright Light"
                    }
                }
            }
        }
    }

    /**
     * Centralized Command Processor
     * Connects voice recognition text to ViewModel actions
     */
    fun processVoiceCommand(text: String) {
        val command = text.lowercase().trim()
        Log.d("VOICE_CMD", "Processing: $command")
        
        viewModelScope.launch {
            var actionTaken = true
            when {
                command.contains("settings") || command.contains("config") -> {
                    VoiceAssistantState.navigationRequest = Screen.Settings.route
                    VoiceAssistantState.assistantStatus = "Opening Settings"
                }
                command.contains("control") || command.contains("manual") -> {
                    VoiceAssistantState.navigationRequest = Screen.Control.route
                    VoiceAssistantState.assistantStatus = "Opening Manual Control"
                }
                command.contains("home") -> {
                    VoiceAssistantState.navigationRequest = Screen.Home.route
                    VoiceAssistantState.assistantStatus = "Opening Home"
                }
                command.contains("visual") || command.contains("hud") -> {
                    VoiceAssistantState.navigationRequest = Screen.Visualization.route
                    VoiceAssistantState.assistantStatus = "Opening Visualization"
                }
                command.contains("dashboard") || command.contains("diagnostic") -> {
                    VoiceAssistantState.navigationRequest = Screen.Dashboard.route
                    VoiceAssistantState.assistantStatus = "Opening Dashboard"
                }
                command.contains("service") -> {
                    VoiceAssistantState.navigationRequest = Screen.Services.route
                    VoiceAssistantState.assistantStatus = "Opening Services"
                }
                command.contains("history") -> {
                    VoiceAssistantState.navigationRequest = Screen.History.route
                    VoiceAssistantState.assistantStatus = "Opening History"
                }
                command.contains("profile") -> {
                    VoiceAssistantState.navigationRequest = Screen.Profile.route
                    VoiceAssistantState.assistantStatus = "Opening Profile"
                }
                command.contains("about") -> {
                    VoiceAssistantState.navigationRequest = Screen.About.route
                    VoiceAssistantState.assistantStatus = "Opening About"
                }

                command.contains("dark mode") || command.contains("light mode") || command.contains("theme") -> {
                    val dark = !(command.contains("light") || command.contains("day"))
                    updateDarkMode(dark)
                    VoiceAssistantState.assistantStatus = if (dark) "Dark Mode Enabled" else "Light Mode Enabled"
                }

                command.contains("auto reconnect") -> {
                    val enabled = !(command.contains("off") || command.contains("disable") || command.contains("stop"))
                    updateAutoReconnectEnabled(enabled)
                    VoiceAssistantState.assistantStatus = if (enabled) "Auto Reconnect Enabled" else "Auto Reconnect Disabled"
                }

                command.contains("voice") && (command.contains("assistant") || command.contains("recognition") || command.contains("integration")) -> {
                    val enabled = !(command.contains("off") || command.contains("disable") || command.contains("stop"))
                    updateVoiceAssistantEnabled(enabled)
                    VoiceAssistantState.assistantStatus = if (enabled) "Voice Assistant Enabled" else "Voice Assistant Disabled"
                }

                command.contains("disconnect") || command.contains("bluetooth off") -> {
                    disconnectEsp32()
                    VoiceAssistantState.assistantStatus = "Disconnecting Bluetooth"
                }

                command.contains("pair list") || command.contains("paired") || command.contains("scan bluetooth") -> {
                    refreshPairedDevices()
                    VoiceAssistantState.assistantStatus = "Refreshing paired devices"
                }

                command.contains("connect") || command.contains("bluetooth on") -> {
                    refreshPairedDevices()
                    val target = extractConnectTarget(command)
                    when {
                        command.contains("esp32") -> {
                            connectToFirstEsp32Device()
                            VoiceAssistantState.assistantStatus = "Connecting to ESP32"
                        }
                        !target.isNullOrBlank() -> {
                            connectToPairedDeviceByQuery(target)
                        }
                        bluetoothMacAddress.isNotBlank() -> {
                            connectToEsp32(bluetoothMacAddress)
                            VoiceAssistantState.assistantStatus = "Connecting using saved device"
                        }
                        else -> {
                            connectToFirstEsp32Device()
                            VoiceAssistantState.assistantStatus = "Trying to connect paired ESP32"
                        }
                    }
                }

                command.contains("high") || command.contains("full beam") -> {
                    setHighBeam(true)
                    VoiceAssistantState.assistantStatus = "High Beam Activated"
                }
                command.contains("low") || command.contains("dipped") -> {
                    setLowBeam(true)
                    VoiceAssistantState.assistantStatus = "Low Beam Activated"
                }
                command.contains("fog") || command.contains("mist") -> {
                    val turnOff = command.contains("off") || command.contains("stop")
                    setFogLight(!turnOff)
                    VoiceAssistantState.assistantStatus = "Fog Light ${if (turnOff) "OFF" else "ON"}"
                }
                command.contains("off") || command.contains("stop") || command.contains("shut") -> {
                    allSystemsOff()
                    VoiceAssistantState.assistantStatus = "All Systems Off"
                }
                command.contains("help") || command.contains("what can you") -> {
                    VoiceAssistantState.assistantStatus = "Try: open settings, connect esp32, dark mode on, fog on"
                }
                else -> {
                    actionTaken = false
                    Log.d("VOICE_CMD", "No mapping found for: $command")
                }
            }
            
            if (actionTaken) {
                delay(1500)
                VoiceAssistantState.isAwake = false
                VoiceAssistantState.assistantStatus = "Say 'Hello Car'"
            }
        }
    }

    // --- REUSABLE CORE ACTIONS ---

    fun setHighBeam(enabled: Boolean) {
        isHighBeamOn = enabled
        if (enabled) isLowBeamOn = false
        
        updateHardwareState()
        
        viewModelScope.launch {
            if (isConnected) {
                bluetoothRepository.setHighBeam(enabled)
                if (enabled) bluetoothRepository.setLowBeam(false)
            }
        }
    }

    fun setLowBeam(enabled: Boolean) {
        isLowBeamOn = enabled
        if (enabled) isHighBeamOn = false

        updateHardwareState()

        viewModelScope.launch {
            if (isConnected) {
                bluetoothRepository.setLowBeam(enabled)
                if (enabled) bluetoothRepository.setHighBeam(false)
            }
        }
    }

    fun setFogLight(enabled: Boolean) {
        isFogLightOn = enabled
        updateHardwareState()
        viewModelScope.launch {
            if (isConnected) {
                bluetoothRepository.setFogLight(enabled)
            }
        }
    }

    fun allSystemsOff() {
        isHighBeamOn = false
        isLowBeamOn = false
        isFogLightOn = false
        updateHardwareState()
        viewModelScope.launch {
            if (isConnected) {
                bluetoothRepository.setHighBeam(false)
                bluetoothRepository.setLowBeam(false)
                bluetoothRepository.setFogLight(false)
            }
        }
    }

    fun enterAutoMode() {
        viewModelScope.launch {
            if (isConnected) {
                val result = bluetoothRepository.setAutoMode()
                if (result.isFailure) {
                    Log.e("MainViewModel", "Failed to send auto mode: ${result.exceptionOrNull()?.message}")
                }
            }
        }
    }

    fun enterManualMode() {
        viewModelScope.launch {
            if (isConnected) {
                val result = bluetoothRepository.setManualMode()
                if (result.isFailure) {
                    Log.e("MainViewModel", "Failed to send manual mode: ${result.exceptionOrNull()?.message}")
                }
            }
        }
    }

    private fun updateHardwareState() {
        if (!bluetoothRepository.isConnected()) {
            sensorRepository.updateLocalBeamState(high = isHighBeamOn, low = isLowBeamOn, fog = isFogLightOn)
        }
    }

    // --- UI WRAPPERS ---

    fun toggleFogLight() = setFogLight(!isFogLightOn)

    fun updateBluetoothMacAddress(mac: String) {
        val sanitized = mac.trim()
        bluetoothMacAddress = sanitized
        viewModelScope.launch {
            preferencesRepository.saveBluetoothMac(sanitized)
        }
    }

    fun updateAutoReconnectEnabled(enabled: Boolean) {
        autoReconnectEnabled = enabled
        viewModelScope.launch {
            preferencesRepository.setAutoReconnect(enabled)
        }
    }

    fun connectToPairedDeviceByQuery(query: String) {
        val key = query.trim().lowercase()
        if (key.isBlank()) {
            bluetoothStatus = "Say device name or address"
            return
        }

        val match = pairedDevices.firstOrNull {
            (it.name ?: "").lowercase().contains(key) || it.address.lowercase().contains(key)
        }

        if (match != null) {
            connectToEsp32(match.address)
            VoiceAssistantState.assistantStatus = "Connecting to ${match.name ?: match.address}"
        } else {
            bluetoothStatus = "No paired device matching '$query'"
            VoiceAssistantState.assistantStatus = "Device not found in paired list"
        }
    }

    private fun extractConnectTarget(command: String): String? {
        val prefixes = listOf("connect to", "connect", "pair with")
        val prefix = prefixes.firstOrNull { command.contains(it) } ?: return null
        val tail = command.substringAfter(prefix, "").trim()
        return tail.removePrefix("device").trim().ifBlank { null }
    }

    // --- OTHER METHODS ---

    fun login(email: String, password: String) {
        authLoading = true
        authError = ""
        viewModelScope.launch {
            try {
                val result = authRepository.login(email, password)
                if (result.isFailure) {
                    authError = result.exceptionOrNull()?.message ?: "Login failed"
                }
            } catch (e: Exception) {
                authError = e.message ?: "Unknown error"
            } finally {
                authLoading = false
            }
        }
    }

    fun register(email: String, p: String, n: String, m: String, num: String, v: String) {
        authLoading = true
        authError = ""
        viewModelScope.launch {
            try {
                val result = authRepository.register(email, p, n, m, num, v)
                if (result.isFailure) {
                    authError = "Registration failed"
                }
            } catch (e: Exception) {
                authError = e.message ?: "Unknown error"
            } finally {
                authLoading = false
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
        }
    }

    private fun loadCurrentUser() {
        viewModelScope.launch {
            val result = authRepository.getCurrentUser()
            if (result.isSuccess) currentUser = result.getOrNull()
        }
    }

    private fun loadServices() {
        viewModelScope.launch {
            val result = serviceRepository.getAvailableServices()
            if (result.isSuccess) availableServices = result.getOrNull() ?: emptyList()
        }
    }

    fun updateDarkMode(enabled: Boolean) {
        isDarkMode = enabled
        viewModelScope.launch {
            preferencesRepository.setDarkMode(enabled)
        }
    }

    fun updateVoiceAssistantEnabled(enabled: Boolean) {
        isVoiceAssistantEnabled = enabled
        viewModelScope.launch {
            preferencesRepository.setVoiceAssistantEnabled(enabled)
        }
    }

    private fun clearUserData() {
        viewModelScope.launch {
            preferencesRepository.clearUserData()
            userName = ""
            userEmail = ""
            vehicleModel = ""
            vehicleNumber = ""
            vin = ""
        }
    }
}
