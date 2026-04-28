package com.example.glareshield.service

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Shared state for the Voice Assistant to communicate with the UI and ViewModel.
 */
object VoiceAssistantState {
    var isAwake by mutableStateOf(false)
    var isListening by mutableStateOf(false)
    var assistantStatus by mutableStateOf("Say 'Hello Car'")
    
    // The "live" text being recognized (for UI display)
    var recognizedText by mutableStateOf("")
    
    // The "final" command to be processed by the ViewModel
    var latestCommand by mutableStateOf<String?>(null)
    
    // For UI navigation requests
    var navigationRequest by mutableStateOf<String?>(null)
}
