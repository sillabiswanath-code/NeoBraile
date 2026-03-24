package com.neobraille

enum class ActionType {
    CLICK, TYPE, QUESTION_SCREEN, QUESTION_WHAT_TO_DO, UNKNOWN
}

data class ProcessedCommand(
    val actionType: ActionType,
    val target: String = "",
    val value: String = "",
    val rawText: String = ""
)

class CommandProcessor {
    fun processCommand(spokenText: String): ProcessedCommand {
        var lowerText = spokenText.lowercase().trim()
        lowerText = lowerText.removeSuffix(".")

        if (lowerText.startsWith("click ") || lowerText.startsWith("tap ")) {
             val target = lowerText.replaceFirst("click ", "").replaceFirst("tap ", "").trim()
             return ProcessedCommand(ActionType.CLICK, target = target, rawText = spokenText)
        }

        if (lowerText.startsWith("type ") || lowerText.startsWith("enter ")) {
             val value = lowerText.replaceFirst("type ", "").replaceFirst("enter ", "").trim()
             return ProcessedCommand(ActionType.TYPE, value = value, rawText = spokenText)
        }

        if (lowerText.contains("what screen") || lowerText.contains("where am i") || lowerText.contains("read screen")) {
            return ProcessedCommand(ActionType.QUESTION_SCREEN, rawText = spokenText)
        }

        if (lowerText.contains("what should i do") || lowerText.contains("help") || lowerText.contains("what next") || lowerText.contains("guide me") || lowerText == "next") {
            return ProcessedCommand(ActionType.QUESTION_WHAT_TO_DO, rawText = spokenText)
        }

        return ProcessedCommand(ActionType.UNKNOWN, rawText = spokenText)
    }
}
