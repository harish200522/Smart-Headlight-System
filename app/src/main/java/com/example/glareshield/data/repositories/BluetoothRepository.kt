package com.example.glareshield.data.repositories

import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothSocket
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID

class BluetoothRepository(private val bluetoothAdapter: BluetoothAdapter?) {
    
    companion object {
        private const val UUID_STRING = "00001101-0000-1000-8000-00805F9B34FB"
        private const val TAG = "BluetoothRepository"
    }

    private var bluetoothSocket: BluetoothSocket? = null
    private var inputStream: InputStream? = null
    private var bufferedReader: BufferedReader? = null
    private var outputStream: OutputStream? = null
    private var isConnected = false

    suspend fun connectToDevice(macAddress: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            bluetoothAdapter?.cancelDiscovery()
            val device = bluetoothAdapter?.getRemoteDevice(macAddress)
            if (device != null) {
                bluetoothSocket = device.createRfcommSocketToServiceRecord(UUID.fromString(UUID_STRING))
                bluetoothSocket?.connect()
                inputStream = bluetoothSocket?.inputStream
                bufferedReader = inputStream?.let { BufferedReader(InputStreamReader(it)) }
                outputStream = bluetoothSocket?.outputStream
                isConnected = true
                Log.d(TAG, "Connected to $macAddress")
                Result.success(Unit)
            } else {
                Result.failure(Exception("Device not found"))
            }
        } catch (e: Exception) {
            isConnected = false
            Log.e(TAG, "Connection error: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun disconnect(): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            bluetoothSocket?.close()
            bufferedReader?.close()
            inputStream?.close()
            outputStream?.close()
            isConnected = false
            Log.d(TAG, "Disconnected")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e(TAG, "Disconnect error: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun sendCommand(command: Char): Result<Unit> = withContext(Dispatchers.IO) {
        sendData(command.toString())
    }

    suspend fun sendData(data: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            if (data.isBlank()) {
                return@withContext Result.failure(Exception("Cannot send empty data"))
            }

            val socket = bluetoothSocket
            val out = outputStream
            if (!isConnected || socket == null || out == null) {
                return@withContext Result.failure(Exception("Bluetooth socket is not connected"))
            }

            out.write(data.toByteArray(Charsets.UTF_8))
            out.flush()
            Log.d(TAG, "Sent data: $data")
            Result.success(Unit)
        } catch (e: Exception) {
            isConnected = false
            Log.e(TAG, "Send data error: ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun setHighBeam(enabled: Boolean): Result<Unit> {
        if (!enabled) return Result.success(Unit)
        return sendData("H")
    }

    suspend fun setLowBeam(enabled: Boolean): Result<Unit> {
        if (!enabled) return Result.success(Unit)
        return sendData("L")
    }

    suspend fun setFogLight(enabled: Boolean): Result<Unit> {
        return sendData(if (enabled) "1" else "0")
    }

    suspend fun setAutoMode(): Result<Unit> {
        return sendData("A")
    }

    suspend fun setManualMode(): Result<Unit> {
        return sendData("M")
    }

    suspend fun readData(): Result<String> = withContext(Dispatchers.IO) {
        try {
            val socket = bluetoothSocket
            val reader = bufferedReader
            if (isConnected && socket != null && reader != null) {
                val data = reader.readLine()?.trim()
                if (!data.isNullOrEmpty()) {
                    Log.d(TAG, "Received: $data")
                    Result.success(data)
                } else {
                    Result.failure(Exception("No data received"))
                }
            } else {
                Result.failure(Exception("Not connected to device"))
            }
        } catch (e: Exception) {
            isConnected = false
            Log.e(TAG, "Read error: ${e.message}")
            Result.failure(e)
        }
    }

    fun isConnected(): Boolean = isConnected

    fun getPairedDevices(): List<BluetoothDevice>? {
        return try {
            bluetoothAdapter?.bondedDevices?.toList()
        } catch (e: SecurityException) {
            Log.e(TAG, "Bluetooth permissions missing for bondedDevices", e)
            null
        } catch (e: Exception) {
            Log.e(TAG, "Error getting bonded devices", e)
            null
        }
    }
}
