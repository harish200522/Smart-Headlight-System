package com.example.glareshield.data.models

import kotlinx.serialization.Serializable

@Serializable
enum class ServiceType {
    CAR_WASH, OIL_CHANGE, TIRE_SERVICE, REPAIR, BATTERY, BRAKES
}

@Serializable
data class Service(
    val id: String = "",
    val name: String = "",
    val type: ServiceType = ServiceType.CAR_WASH,
    val description: String = "",
    val price: Double = 0.0,
    val icon: String = ""
)

@Serializable
data class ServiceHistory(
    val id: String = "",
    val type: ServiceType = ServiceType.CAR_WASH,
    val name: String = "",
    val date: Long = System.currentTimeMillis(),
    val cost: Double = 0.0,
    val provider: String = ""
)

@Serializable
data class ServiceBooking(
    val id: String = "",
    val serviceType: ServiceType = ServiceType.CAR_WASH,
    val serviceName: String = "",
    val bookingDate: Long = System.currentTimeMillis(),
    val status: String = "PENDING",
    val totalCost: Double = 0.0
)
