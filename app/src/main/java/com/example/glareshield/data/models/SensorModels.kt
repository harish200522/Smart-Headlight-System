package com.example.glareshield.data.models

import kotlinx.serialization.Serializable

@Serializable
data class SensorData(
    val lightIntensity: Float = 0f,
    val fogLevel: Float = 0f,
    val batteryVoltage: Float = 12.6f,
    val isHighBeamOn: Boolean = false,
    val isLowBeamOn: Boolean = false,
    val isFogLightOn: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Serializable
data class SensorReading(
    val sensorId: String,
    val value: Float,
    val unit: String,
    val timestamp: Long
)
