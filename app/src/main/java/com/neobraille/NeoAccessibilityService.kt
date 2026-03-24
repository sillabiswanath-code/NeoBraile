package com.neobraille

import android.accessibilityservice.AccessibilityService
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.accessibility.AccessibilityEvent

class NeoAccessibilityService : AccessibilityService() {

    private lateinit var ttsManager: TTSManager
    private lateinit var screenParser: ScreenParser
    private lateinit var contextBuilder: ContextBuilder
    private lateinit var actionExecutor: ActionExecutor
    private lateinit var commandProcessor: CommandProcessor
    private lateinit var voiceManager: VoiceManager
    private lateinit var memoryManager: MemoryManager
    private lateinit var fileLogger: FileLogger
    private lateinit var wakeWordManager: WakeWordManager

    private var currentElements: List<ParsedElement> = emptyList()
    private val handler = Handler(Looper.getMainLooper())
    private var isAssistantActive = false

    private val triggerReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == "com.neobraille.TRIGGER_LISTEN") {
                wakeWordManager.triggerWakeWord()
            }
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        Log.d("NeoBraille", "Service Connected")
        
        memoryManager = MemoryManager(this)
        fileLogger = FileLogger(this)
        fileLogger.log("Service Started")

        screenParser = ScreenParser()
        contextBuilder = ContextBuilder()
        actionExecutor = ActionExecutor()
        commandProcessor = CommandProcessor()

        ttsManager = TTSManager(this) {
            ttsManager.speak("Neo Braille Accessibility Service is ready.")
        }

        voiceManager = VoiceManager(
            context = this,
            onCommandReceived = { processVoiceCommand(it) },
            onTimeout = { 
                if (isAssistantActive) {
                    fileLogger.log("Listening timeout, stopping continuous loop.")
                    isAssistantActive = false
                    ttsManager.speak("Voice assistant resting.")
                }
            },
            onErrorReceived = { errorMsg ->
                fileLogger.log("Voice Error: \$errorMsg")
                if (isAssistantActive) {
                    isAssistantActive = false
                }
            }
        )

        wakeWordManager = WakeWordManager(this) {
            fileLogger.log("Wake word detected")
            if (!ttsManager.isReady) return@WakeWordManager
            
            ttsManager.speak("I am listening.")
            isAssistantActive = true
            handler.postDelayed({ voiceManager.startListening() }, 1000)
        }
        wakeWordManager.startListening()

        val filter = IntentFilter("com.neobraille.TRIGGER_LISTEN")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                registerReceiver(triggerReceiver, filter, RECEIVER_EXPORTED)
            } else {
                registerReceiver(triggerReceiver, filter)
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        when (event.eventType) {
             AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED,
             AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED -> {
                 handler.removeCallbacks(parseRunnable)
                 handler.postDelayed(parseRunnable, 1000)
             }
        }
    }

    private val parseRunnable = Runnable {
        val root = rootInActiveWindow
        if (root != null) {
            currentElements = screenParser.parseScreen(root)
            val summary = contextBuilder.buildSummary(currentElements)
            fileLogger.log("Parsed Screen: \$summary")
        }
    }

    private fun processVoiceCommand(commandText: String) {
        fileLogger.log("User said: \$commandText")
        val parsedCmd = commandProcessor.processCommand(commandText)
        
        var delayNextListening = 1000L
        
        when (parsedCmd.actionType) {
            ActionType.CLICK -> {
                val success = actionExecutor.executeClick(currentElements, parsedCmd.target)
                if (success) {
                    ttsManager.speak("Clicked \${parsedCmd.target}")
                    fileLogger.log("Action: Clicked \${parsedCmd.target}")
                } else {
                    ttsManager.speak("Cannot find \${parsedCmd.target}")
                }
                delayNextListening = 2000L
            }
            ActionType.TYPE -> {
                val memoryValue = memoryManager.getSavedValueForPrompt(parsedCmd.value) ?: parsedCmd.value
                val success = actionExecutor.executeTypeText(currentElements, memoryValue)
                if (success) {
                    ttsManager.speak("Typed text")
                    fileLogger.log("Action: Typed \$memoryValue")
                } else {
                    ttsManager.speak("Cannot find input field")
                }
                delayNextListening = 2000L
            }
            ActionType.QUESTION_SCREEN -> {
                val summary = contextBuilder.buildSummary(currentElements)
                ttsManager.speak(summary)
                delayNextListening = 3000L
            }
            ActionType.QUESTION_WHAT_TO_DO -> {
                val guidance = contextBuilder.getNextActionGuidance(currentElements)
                ttsManager.speak(guidance)
                delayNextListening = 3000L
            }
            ActionType.UNKNOWN -> {
                ttsManager.speak("Say again")
                delayNextListening = 1500L
            }
        }
        
        if (isAssistantActive) {
            handler.postDelayed({ voiceManager.startListening() }, delayNextListening)
        }
    }

    override fun onInterrupt() {
        fileLogger.log("Service Interrupted")
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(triggerReceiver)
        wakeWordManager.stopListening()
        ttsManager.shutdown()
        voiceManager.destroy()
        fileLogger.log("Service Destroyed")
    }
}
