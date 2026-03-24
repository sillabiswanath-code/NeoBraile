package com.neobraille

import android.view.accessibility.AccessibilityNodeInfo

data class ParsedElement(
    val text: String,
    val type: String,
    val isClickable: Boolean,
    val isFocused: Boolean,
    val node: AccessibilityNodeInfo
)

class ScreenParser {
    fun parseScreen(rootNode: AccessibilityNodeInfo?): List<ParsedElement> {
        val elements = mutableListOf<ParsedElement>()
        if (rootNode == null) return elements
        traverseNode(rootNode, elements)
        return elements
    }

    private fun traverseNode(node: AccessibilityNodeInfo, elements: MutableList<ParsedElement>) {
        val text = (node.text ?: node.contentDescription ?: "").toString().trim()
        val className = node.className?.toString() ?: ""
        
        val isClickable = node.isClickable
        val isFocused = node.isFocused
        val isEditable = node.isEditable

        var type = "text"
        if (isEditable || className.contains("EditText")) {
            type = "input"
        } else if (isClickable || className.contains("Button") || className.contains("ImageButton")) {
            type = "button"
        }

        if (text.isNotEmpty() || type == "input" || type == "button") {
            elements.add(ParsedElement(text, type, isClickable, isFocused, node))
        }

        for (i in 0 until node.childCount) {
            val child = node.getChild(i)
            if (child != null) {
                traverseNode(child, elements)
            }
        }
    }
}
