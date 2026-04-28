package com.example.glareshield.data.repositories

import com.example.glareshield.data.models.SensorData
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import android.util.Log
import kotlin.random.Random

class SensorRepository(
    private val bluetoothRepository: BluetoothRepository,
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    
    private val _sensorData = MutableStateFlow(SensorData())
    val sensorData = _sensorData.asStateFlow()
    private val _latestBluetoothMessage = MutableStateFlow("")
    val latestBluetoothMessage = _latestBluetoothMessage.asStateFlow()
    private val random = Random(System.currentTimeMillis())

    private var lastSaveTime = 0L
    private val SAVE_INTERVAL_MS = 10000 // Save every 10 seconds to avoid Firestore quotas

    fun getSensorDataStream(): Flow<SensorData> = flow {
        while (true) {
            val dataToEmit: SensorData
            if (bluetoothRepository.isConnected()) {
                val result = bluetoothRepository.readData()
                if (result.isSuccess) {
                    val rawData = result.getOrNull()
                    if (rawData != null) {
                        val latestMessage = extractLatestMessage(rawData)
                        _latestBluetoothMessage.value = latestMessage
                        val parsedData = parseESP32Data(latestMessage)
                        dataToEmit = parsedData ?: _sensorData.value
                    } else {
                        dataToEmit = _sensorData.value
                    }
                } else {
                    dataToEmit = _sensorData.value
                }
            } else {
                val simulatedLight = (800f + random.nextFloat() * 100f).coerceIn(0f, 1000f)
                val simulatedFog = (10f + random.nextFloat() * 5f).coerceIn(0f, 100f)
                val simulatedVolt = (12.4f + random.nextFloat() * 0.4f)
                
                val currentData = _sensorData.value
                dataToEmit = currentData.copy(
                    lightIntensity = simulatedLight,
                    fogLevel = simulatedFog,
                    batteryVoltage = simulatedVolt,
                    timestamp = System.currentTimeMillis()
                )
            }

            _sensorData.value = dataToEmit
            emit(dataToEmit)
            
            // Log to Database if user is logged in
            saveSensorDataToFirestore(dataToEmit)

            if (!bluetoothRepository.isConnected()) {
                delay(300)
            }
        }
    }

    private fun saveSensorDataToFirestore(data: SensorData) {
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastSaveTime < SAVE_INTERVAL_MS) return

        val userId = auth.currentUser?.uid ?: return
        
        lastSaveTime = currentTime
        
        firestore.collection("users")
            .document(userId)
            .collection("sensor_history")
            .add(data)
            .addOnFailureListener { e ->
                Log.e("SensorRepository", "Error saving sensor data", e)
            }
    }

    private fun extractLatestMessage(data: String): String {
        val segments = data
            .split("\n", "\r")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        return if (segments.isNotEmpty()) segments.last() else data.trim()
    }

    fun updateLocalBeamState(high: Boolean? = null, low: Boolean? = null, fog: Boolean? = null) {
        val current = _sensorData.value
        _sensorData.value = current.copy(
            isHighBeamOn = high ?: current.isHighBeamOn,
            isLowBeamOn = low ?: current.isLowBeamOn,
            isFogLightOn = fog ?: current.isFogLightOn
        )
    }

    private fun parseESP32Data(data: String): SensorData? {
        return try {
            val normalized = data.trim().uppercase()
            if (normalized == "DARK" || normalized == "BRIGHT") {
                val isDark = normalized == "DARK"
                val current = _sensorData.value
                return current.copy(
                    lightIntensity = if (isDark) 120f else 920f,
                    timestamp = System.currentTimeMillis()
                )
            }

            val parts = data.split(",")
            var light = _sensorData.value.lightIntensity
            var fog = _sensorData.value.fogLevel
            var volt = _sensorData.value.batteryVoltage
            var high = _sensorData.value.isHighBeamOn
            var low = _sensorData.value.isLowBeamOn
            var fogL = _sensorData.value.isFogLightOn

            parts.forEach { part ->
                val kv = part.split(":")
                if (kv.size == 2) {
                    when (kv[0].trim()) {
                        "L" -> light = kv[1].trim().toFloat()
                        "F" -> fog = kv[1].trim().toFloat()
                        "V" -> volt = kv[1].trim().toFloat()
                        "H" -> high = kv[1].trim() == "1"
                        "LB" -> low = kv[1].trim() == "1"
                        "FL" -> fogL = kv[1].trim() == "1"
                    }
                }
            }

            SensorData(light, fog, volt, high, low, fogL, System.currentTimeMillis())
        } catch (e: Exception) {
            null
        }
    }

    suspend fun getSingleSensorReading(): SensorData = _sensorData.value
}
