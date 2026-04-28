package com.example.glareshield.data.repositories

import com.example.glareshield.data.models.Service
import com.example.glareshield.data.models.ServiceHistory
import com.example.glareshield.data.models.ServiceType
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import android.util.Log

class ServiceRepository(private val firestore: FirebaseFirestore) {

    private fun getMockServices(): List<Service> = listOf(
        Service(
            id = "1",
            name = "Car Wash",
            type = ServiceType.CAR_WASH,
            description = "Premium car wash with wax coating",
            price = 299.0,
            icon = "wash"
        ),
        Service(
            id = "2",
            name = "Oil Change",
            type = ServiceType.OIL_CHANGE,
            description = "Complete oil and filter replacement",
            price = 499.0,
            icon = "oil"
        ),
        Service(
            id = "3",
            name = "Tire Service",
            type = ServiceType.TIRE_SERVICE,
            description = "Tire rotation, balance, and alignment",
            price = 899.0,
            icon = "tire"
        ),
        Service(
            id = "4",
            name = "Repair",
            type = ServiceType.REPAIR,
            description = "General vehicle repair and maintenance",
            price = 1500.0,
            icon = "repair"
        ),
        Service(
            id = "5",
            name = "Battery Service",
            type = ServiceType.BATTERY,
            description = "Battery check and replacement",
            price = 799.0,
            icon = "battery"
        ),
        Service(
            id = "6",
            name = "Brake Service",
            type = ServiceType.BRAKES,
            description = "Brake pads and rotor replacement",
            price = 1199.0,
            icon = "brakes"
        )
    )

    private fun getMockServiceHistory(): List<ServiceHistory> = listOf(
        ServiceHistory(
            id = "h1",
            type = ServiceType.CAR_WASH,
            name = "Car Wash",
            date = System.currentTimeMillis() - 7 * 24 * 60 * 60 * 1000,
            cost = 299.0,
            provider = "Premium Car Wash Center"
        ),
        ServiceHistory(
            id = "h2",
            type = ServiceType.OIL_CHANGE,
            name = "Oil Change",
            date = System.currentTimeMillis() - 14 * 24 * 60 * 60 * 1000,
            cost = 499.0,
            provider = "AutoCare Service Station"
        ),
        ServiceHistory(
            id = "h3",
            type = ServiceType.BRAKES,
            name = "Brake Service",
            date = System.currentTimeMillis() - 30 * 24 * 60 * 60 * 1000,
            cost = 1199.0,
            provider = "Advanced Auto Repair"
        ),
        ServiceHistory(
            id = "h4",
            type = ServiceType.TIRE_SERVICE,
            name = "Tire Service",
            date = System.currentTimeMillis() - 60 * 24 * 60 * 60 * 1000,
            cost = 899.0,
            provider = "Tire Plus"
        )
    )

    suspend fun getAvailableServices(): Result<List<Service>> = try {
        // For now, return mock services
        // In a real app, fetch from Firestore
        Result.success(getMockServices())
    } catch (e: Exception) {
        Log.e("ServiceRepository", "Error fetching services: ${e.message}")
        Result.failure(e)
    }

    suspend fun getServiceHistory(userId: String): Result<List<ServiceHistory>> = try {
        // For now, return mock history
        // In a real app, fetch from Firestore
        Result.success(getMockServiceHistory())
    } catch (e: Exception) {
        Log.e("ServiceRepository", "Error fetching service history: ${e.message}")
        Result.failure(e)
    }

    suspend fun bookService(userId: String, serviceId: String): Result<String> = try {
        val services = getAvailableServices().getOrNull() ?: emptyList()
        val service = services.find { it.id == serviceId }
        
        if (service != null) {
            val bookingData = mapOf(
                "userId" to userId,
                "serviceId" to serviceId,
                "serviceName" to service.name,
                "price" to service.price,
                "timestamp" to System.currentTimeMillis(),
                "status" to "PENDING"
            )
            
            val docRef = firestore.collection("bookings").add(bookingData).await()
            Result.success(docRef.id)
        } else {
            Result.failure(Exception("Service not found"))
        }
    } catch (e: Exception) {
        Log.e("ServiceRepository", "Error booking service: ${e.message}")
        Result.failure(e)
    }
}
