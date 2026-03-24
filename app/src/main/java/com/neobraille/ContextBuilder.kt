package com.neobraille

class ContextBuilder {
    fun buildSummary(elements: List<ParsedElement>): String {
        if (elements.isEmpty()) return "Screen is empty. Tap anywhere to explore."

        val inputs = elements.filter { it.type == "input" }
        val buttons = elements.filter { it.type == "button" }
        val allText = elements.joinToString(" ") { it.text }.lowercase()

        val screenType = when {
            allText.contains("login") || allText.contains("sign in") -> "Login screen."
            allText.contains("register") || allText.contains("sign up") -> "Registration screen."
            allText.contains("settings") -> "Settings screen."
            else -> "A new screen."
        }

        val guidance = when {
            inputs.isNotEmpty() -> {
                val inputDesc = inputs.first().text.takeIf { it.isNotBlank() } ?: "information"
                "Enter $inputDesc first."
            }
            buttons.isNotEmpty() -> {
                val btnDesc = buttons.first().text.takeIf { it.isNotBlank() } ?: "a button"
                "You can click $btnDesc."
            }
            else -> "Swipe to read."
        }

        return "$screenType $guidance"
    }

    fun getNextActionGuidance(elements: List<ParsedElement>): String {
        val inputs = elements.filter { it.type == "input" }
        if (inputs.isNotEmpty()) {
            return "Please fill in the next field."
        }
        return "What would you like to do?"
    }
}
