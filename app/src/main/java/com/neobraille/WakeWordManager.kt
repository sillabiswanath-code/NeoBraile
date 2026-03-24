package com.neobraille

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log

class WakeWordManager(private val context: Context, private val onWakeWordDetected: () -> Unit) {
    private var isListening = false
    private val handler = Handler(Looper.getMainLooper())

    fun startListening() {
        if (isListening) return
        isListening = true
        Log.d("WakeWordManager", "Started listening for wake word...")
        
        // Simulating the wake word engine. In real-world, we'd use Porcupine or PocketSphinx.
    }

    fun stopListening() {
        isListening = false
        Log.d("WakeWordManager", "Stopped listening for wake word.")
    }
    
    // Explicit trigger for use in MainActivity or AccessibilityService
    fun triggerWakeWord() {
        if (isListening) {
             Log.d("WakeWordManager", "Wake word detected!")
             onWakeWordDetected()
        }
    }
}
