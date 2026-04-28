package com.example.glareshield.data.models

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val uid: String = "",
    val email: String = "",
    val commanderName: String = "",
    val vehicleModel: String = "",
    val vehicleNumber: String = "",
    val vin: String = ""
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class RegisterRequest(
    val email: String,
    val password: String,
    val commanderName: String,
    val vehicleModel: String,
    val vehicleNumber: String,
    val vin: String
)

@Serializable
data class AuthResponse(
    val uid: String,
    val email: String,
    val success: Boolean,
    val message: String = ""
)
