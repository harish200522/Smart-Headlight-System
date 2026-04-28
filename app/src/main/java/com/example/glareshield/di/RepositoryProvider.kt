package com.example.glareshield.di

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothManager
import android.content.Context
import com.example.glareshield.data.preferences.PreferencesRepository
import com.example.glareshield.data.repositories.AuthRepository
import com.example.glareshield.data.repositories.BluetoothRepository
import com.example.glareshield.data.repositories.SensorRepository
import com.example.glareshield.data.repositories.ServiceRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

object RepositoryProvider {
    private var authRepository: AuthRepository? = null
    private var preferencesRepository: PreferencesRepository? = null
    private var sensorRepository: SensorRepository? = null
    private var bluetoothRepository: BluetoothRepository? = null
    private var serviceRepository: ServiceRepository? = null

    @Synchronized
    fun initializeRepositories(context: Context) {
        val firestore = FirebaseFirestore.getInstance()
        val auth = FirebaseAuth.getInstance()

        // Only initialize if not already done to preserve state (especially Bluetooth connection)
        if (preferencesRepository == null) {
            preferencesRepository = PreferencesRepository(context.applicationContext)
        }

        if (authRepository == null) {
            authRepository = AuthRepository(
                auth,
                firestore,
                preferencesRepository!!
            )
        }

        if (bluetoothRepository == null) {
            val bluetoothManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager
            val bluetoothAdapter = bluetoothManager.adapter
            bluetoothRepository = BluetoothRepository(bluetoothAdapter)
        }

        if (sensorRepository == null) {
            sensorRepository = SensorRepository(bluetoothRepository!!, firestore, auth)
        }

        if (serviceRepository == null) {
            serviceRepository = ServiceRepository(firestore)
        }
    }

    fun getAuthRepository(): AuthRepository {
        return authRepository ?: throw IllegalStateException("Repositories not initialized")
    }

    fun getPreferencesRepository(): PreferencesRepository {
        return preferencesRepository ?: throw IllegalStateException("Repositories not initialized")
    }

    fun getSensorRepository(): SensorRepository {
        return sensorRepository ?: throw IllegalStateException("Repositories not initialized")
    }

    fun getBluetoothRepository(): BluetoothRepository {
        return bluetoothRepository ?: throw IllegalStateException("Repositories not initialized")
    }

    fun getServiceRepository(): ServiceRepository {
        return serviceRepository ?: throw IllegalStateException("Repositories not initialized")
    }
}
