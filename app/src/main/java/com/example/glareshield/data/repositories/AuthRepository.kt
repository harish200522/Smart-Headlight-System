package com.example.glareshield.data.repositories

import com.example.glareshield.data.models.AuthResponse
import com.example.glareshield.data.models.User
import com.example.glareshield.data.preferences.PreferencesRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import android.util.Log

class AuthRepository(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val preferencesRepository: PreferencesRepository
) {

    /**
     * Exposes the current authentication state as a Flow.
     * This will emit whenever the user logs in or out.
     */
    val authState: Flow<Boolean> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            trySend(auth.currentUser != null)
        }
        firebaseAuth.addAuthStateListener(listener)
        // Emit the initial state
        trySend(firebaseAuth.currentUser != null)
        awaitClose {
            firebaseAuth.removeAuthStateListener(listener)
        }
    }

    suspend fun login(email: String, password: String): Result<AuthResponse> = try {
        val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
        val user = result.user
        if (user != null) {
            // Fetch additional user info from Firestore to save locally
            val userDoc = firestore.collection("users").document(user.uid).get().await()
            val userData = userDoc.toObject(User::class.java)
            
            preferencesRepository.saveUserData(
                user.uid, 
                user.email ?: email, 
                userData?.commanderName ?: ""
            )
            
            if (userData != null) {
                preferencesRepository.saveVehicleData(
                    userData.vehicleModel,
                    userData.vehicleNumber,
                    userData.vin
                )
            }

            Result.success(
                AuthResponse(
                    uid = user.uid,
                    email = user.email ?: email,
                    success = true,
                    message = "Login successful"
                )
            )
        } else {
            Result.failure(Exception("User is null"))
        }
    } catch (e: Exception) {
        Log.e("AuthRepository", "Login error: ${e.message}")
        Result.failure(e)
    }

    suspend fun register(
        email: String,
        password: String,
        commanderName: String,
        vehicleModel: String,
        vehicleNumber: String,
        vin: String
    ): Result<AuthResponse> = try {
        val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
        val user = result.user
        if (user != null) {
            val userData = User(
                uid = user.uid,
                email = email,
                commanderName = commanderName,
                vehicleModel = vehicleModel,
                vehicleNumber = vehicleNumber,
                vin = vin
            )
            firestore.collection("users").document(user.uid).set(userData).await()
            
            // Save to local preferences
            preferencesRepository.saveUserData(user.uid, email, commanderName)
            preferencesRepository.saveVehicleData(vehicleModel, vehicleNumber, vin)
            
            Result.success(
                AuthResponse(
                    uid = user.uid,
                    email = email,
                    success = true,
                    message = "Registration successful"
                )
            )
        } else {
            Result.failure(Exception("User is null"))
        }
    } catch (e: Exception) {
        Log.e("AuthRepository", "Register error: ${e.message}")
        Result.failure(e)
    }

    suspend fun logout(): Result<Unit> = try {
        firebaseAuth.signOut()
        preferencesRepository.clearUserData()
        Result.success(Unit)
    } catch (e: Exception) {
        Log.e("AuthRepository", "Logout error: ${e.message}")
        Result.failure(e)
    }

    suspend fun getCurrentUser(): Result<User?> = try {
        val firebaseUser = firebaseAuth.currentUser
        if (firebaseUser != null) {
            val userDoc = firestore.collection("users").document(firebaseUser.uid).get().await()
            val user = userDoc.toObject(User::class.java)
            Result.success(user)
        } else {
            Result.success(null)
        }
    } catch (e: Exception) {
        Log.e("AuthRepository", "Get current user error: ${e.message}")
        Result.failure(e)
    }

    fun isUserLoggedIn(): Boolean = firebaseAuth.currentUser != null
}
