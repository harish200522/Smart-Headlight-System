package com.example.glareshield.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import com.example.glareshield.di.RepositoryProvider
import com.example.glareshield.data.repositories.BluetoothRepository
import com.example.glareshield.data.preferences.PreferencesRepository
import com.example.glareshield.ui.navigation.Screen
import kotlinx.coroutines.*
import java.util.*

class VoiceRecognitionService : Service(), RecognitionListener {

    private var speechRecognizer: SpeechRecognizer? = null
    private lateinit var bluetoothRepository: BluetoothRepository
    private lateinit var preferencesRepository: PreferencesRepository
    private val serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var isCurrentlyListening = false
    private var wakeWordTimeoutJob: Job? = null
    private var toneGenerator: ToneGenerator? = null
    private var isTransitioning = false

    companion object {
        private const val WAKE_WORD = "hello car"
        private const val WAKE_WORD_TIMEOUT_MS = 10000L // 10 seconds to give a command
        private const val NOTIFICATION_ID = 1001
        private const val CHANNEL_ID = "voice_recognition_channel"
        private const val TAG = "VoiceAssistant"
    }

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "Service created")

        createNotificationChannel()
        toneGenerator = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 100)
        
        val notification = createNotification("Assistant Active: Say 'Hello Car'")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }

        RepositoryProvider.initializeRepositories(this)
        bluetoothRepository = RepositoryProvider.getBluetoothRepository()
        preferencesRepository = RepositoryProvider.getPreferencesRepository()

        initializeSpeechRecognizer()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Voice Assistant",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "GlareShield Voice Assistant"
                setShowBadge(false)
            }
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(status: String): Notification {
        val intent = packageManager.getLaunchIntentForPackage(packageName)
        val pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE)

        return Notification.Builder(this, CHANNEL_ID)
            .setContentTitle("GlareShield AI Assistant")
            .setContentText(status)
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .build()
    }

    private fun updateNotification(status: String) {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, createNotification(status))
    }

    private fun initializeSpeechRecognizer() {
        if (speechRecognizer != null) {
            speechRecognizer?.destroy()
        }
        try {
            if (SpeechRecognizer.isRecognitionAvailable(this)) {
                speechRecognizer = SpeechRecognizer.createSpeechRecognizer(applicationContext)
                speechRecognizer?.setRecognitionListener(this)
                Log.d(TAG, "SpeechRecognizer initialized successfully")
            } else {
                Log.e(TAG, "Speech recognition NOT available")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Initialization error: ${e.message}")
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "onStartCommand called")
        if (!isCurrentlyListening) {
            startListening()
        }
        return START_STICKY
    }

    private fun startListening() {
        if (speechRecognizer == null) {
            initializeSpeechRecognizer()
        }
        
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().toString())
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 3)
            // Ensure continuous listening behavior
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
            }
        }

        try {
            speechRecognizer?.startListening(intent)
            isCurrentlyListening = true
            VoiceAssistantState.isListening = true
            Log.d(TAG, "Microphone ON. Mode: ${if (!VoiceAssistantState.isAwake) "Wake Word" else "Command"}")
        } catch (e: Exception) {
            Log.e(TAG, "startListening error: ${e.message}")
            restartListening(1000)
        }
    }

    private fun restartListening(delayMs: Long = 500) {
        if (isTransitioning) return
        
        isCurrentlyListening = false
        VoiceAssistantState.isListening = false
        serviceScope.launch {
            delay(delayMs)
            if (!isCurrentlyListening) {
                startListening()
            }
        }
    }

    private fun playConfirmationTone() {
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 150)
        } catch (e: Exception) {
            Log.e(TAG, "Tone error: ${e.message}")
        }
    }

    private fun processSpeech(text: String) {
        val input = text.lowercase(Locale.ROOT).trim()
        VoiceAssistantState.recognizedText = input // For UI debugging
        Log.d(TAG, "Processing speech: '$input'")

        if (!VoiceAssistantState.isAwake) {
            if (input.contains(WAKE_WORD) || input.contains("car") || input.contains("hello")) {
                Log.d(TAG, "WAKE WORD MATCHED")
                activateAssistant()
            }
        } else {
            handleCommand(input)
        }
    }

    private fun activateAssistant() {
        if (isTransitioning) return
        isTransitioning = true
        
        VoiceAssistantState.isAwake = true
        VoiceAssistantState.assistantStatus = "Listening for command..."
        updateNotification("Listening for command...")
        playConfirmationTone()
        
        serviceScope.launch {
            Log.d(TAG, "Resetting recognizer for command mode...")
            speechRecognizer?.stopListening()
            delay(500) // Recommended delay
            isCurrentlyListening = false
            isTransitioning = false
            startListening()
            
            // Start timeout for command mode
            wakeWordTimeoutJob?.cancel()
            wakeWordTimeoutJob = serviceScope.launch {
                delay(WAKE_WORD_TIMEOUT_MS)
                if (VoiceAssistantState.isAwake) {
                    Log.d(TAG, "Command timeout - reverting to wake mode")
                    resetToWakeMode()
                    restartListening(300)
                }
            }
        }
    }

    private fun resetToWakeMode() {
        VoiceAssistantState.isAwake = false
        VoiceAssistantState.assistantStatus = "Say 'Hello Car'"
        updateNotification("Assistant Active: Say 'Hello Car'")
        Log.d(TAG, "Returning to Wake Word Mode")
        wakeWordTimeoutJob?.cancel()
    }

    private fun handleCommand(command: String) {
        Log.d(TAG, "Forwarding Command to Bridge: '$command'")
        // Hand off logic to ViewModel through the shared state bridge
        VoiceAssistantState.latestCommand = command
        
        // Note: resetToWakeMode() is now handled by the ViewModel after processing
    }

    override fun onPartialResults(partialResults: Bundle?) {
        val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
        if (!matches.isNullOrEmpty()) {
            val partialText = matches[0].lowercase(Locale.ROOT)
            VoiceAssistantState.recognizedText = partialText
            
            if (!VoiceAssistantState.isAwake && (partialText.contains(WAKE_WORD) || partialText.contains("hello car"))) {
                Log.d(TAG, "Wake word detected in Partial Results")
                speechRecognizer?.cancel()
                activateAssistant()
            }
        }
    }

    override fun onResults(results: Bundle?) {
        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
        if (!matches.isNullOrEmpty()) {
            val resultText = matches[0]
            processSpeech(resultText)
        }
        
        if (!isTransitioning) {
            restartListening(300)
        }
    }

    override fun onError(error: Int) {
        val message = when (error) {
            SpeechRecognizer.ERROR_AUDIO -> "Audio recording error"
            SpeechRecognizer.ERROR_CLIENT -> "Client side error"
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Insufficient permissions"
            SpeechRecognizer.ERROR_NETWORK -> "Network error"
            SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network timeout"
            SpeechRecognizer.ERROR_NO_MATCH -> "No speech match"
            SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Recognizer busy"
            SpeechRecognizer.ERROR_SERVER -> "Server error"
            SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech input"
            else -> "Unknown error"
        }
        Log.e(TAG, "Speech Error ($error): $message")
        
        if (!isTransitioning) {
            val delay = if (error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY) 1000L else 500L
            restartListening(delay)
        }
    }

    override fun onEndOfSpeech() { 
        isCurrentlyListening = false
        VoiceAssistantState.isListening = false
        Log.d(TAG, "End of speech detected")
    }

    override fun onReadyForSpeech(params: Bundle?) {
        Log.d(TAG, "Ready for speech")
        isCurrentlyListening = true
        VoiceAssistantState.isListening = true
    }
    
    override fun onBeginningOfSpeech() {
        Log.d(TAG, "Beginning of speech")
    }
    
    override fun onRmsChanged(rmsdB: Float) {}
    override fun onBufferReceived(buffer: ByteArray?) {}
    override fun onEvent(eventType: Int, params: Bundle?) {}

    override fun onDestroy() {
        Log.d(TAG, "Service being destroyed")
        super.onDestroy()
        isTransitioning = true // Stop any restarts
        speechRecognizer?.destroy()
        speechRecognizer = null
        toneGenerator?.release()
        serviceScope.cancel()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
