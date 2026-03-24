package com.neobraille

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log

class VoiceManager(
    private val context: Context,
    private val onCommandReceived: (String) -> Unit,
    private val onTimeout: () -> Unit,
    private val onErrorReceived: (String) -> Unit
) {
    private var speechRecognizer: SpeechRecognizer? = null
    var isListening = false
        private set
    private val mainHandler = Handler(Looper.getMainLooper())
    private val timeoutRunnable = Runnable { 
        Log.d("VoiceManager", "Listening timeout")
        stopListening()
        onTimeout() 
    }

    init {
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context)
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { Log.d("VoiceManager", "Ready for speech") }
            override fun onBeginningOfSpeech() { 
                Log.d("VoiceManager", "Beginning of speech") 
                resetTimeout(8000) // Give more time once they start talking
            }
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { Log.d("VoiceManager", "End of speech") }
            override fun onError(error: Int) {
                Log.e("VoiceManager", "Speech error: \$error")
                stopListening()
                if (error != SpeechRecognizer.ERROR_CLIENT && error != SpeechRecognizer.ERROR_NO_MATCH) {
                    onErrorReceived("Error \$error")
                } else {
                    onTimeout()
                }
            }
            override fun onResults(results: Bundle?) {
                stopListening()
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                if (!matches.isNullOrEmpty()) {
                    onCommandReceived(matches[0])
                } else {
                    onTimeout()
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
    }

    fun startListening() {
        if (isListening) return
        isListening = true
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        try {
            speechRecognizer?.startListening(intent)
            startTimeout(5000)
        } catch (e: Exception) {
            e.printStackTrace()
            isListening = false
            onErrorReceived("Failed to start listening")
        }
    }

    fun stopListening() {
        if (!isListening) return
        isListening = false
        speechRecognizer?.stopListening()
        cancelTimeout()
    }

    fun destroy() {
        stopListening()
        speechRecognizer?.destroy()
    }

    private fun startTimeout(delayMs: Long) {
        mainHandler.postDelayed(timeoutRunnable, delayMs)
    }

    private fun resetTimeout(delayMs: Long) {
        cancelTimeout()
        mainHandler.postDelayed(timeoutRunnable, delayMs)
    }

    private fun cancelTimeout() {
        mainHandler.removeCallbacks(timeoutRunnable)
    }
}
