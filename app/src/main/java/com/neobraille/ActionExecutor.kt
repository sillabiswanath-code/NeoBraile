package com.neobraille

import android.os.Bundle
import android.util.Log
import android.view.accessibility.AccessibilityNodeInfo

class ActionExecutor {

    fun executeClick(elements: List<ParsedElement>, targetText: String): Boolean {
        val target = targetText.lowercase()
        var bestMatch = elements.firstOrNull { 
            it.isClickable && it.text.lowercase() == target 
        }
        
        if (bestMatch == null) {
            bestMatch = elements.firstOrNull { 
                it.isClickable && it.text.lowercase().contains(target)
            }
        }
        
        if (bestMatch == null) {
             bestMatch = elements.firstOrNull { 
                it.text.lowercase().contains(target)
            }
        }

        if (bestMatch != null) {
            Log.d("ActionExecutor", "Clicking on: \${bestMatch.text}")
            var nodeToClick: AccessibilityNodeInfo? = bestMatch.node
            var clicked = false
            while (nodeToClick != null && !clicked) {
                if (nodeToClick.isClickable) {
                    clicked = nodeToClick.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                }
                if (!clicked) {
                    nodeToClick = nodeToClick.parent
                }
            }
            return clicked
        }
        return false
    }

    fun executeTypeText(elements: List<ParsedElement>, textToType: String): Boolean {
        val inputs = elements.filter { it.type == "input" }
        val targetInput = inputs.firstOrNull { it.isFocused } ?: inputs.firstOrNull()

        if (targetInput != null) {
            val arguments = Bundle().apply {
                putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, textToType)
            }
            Log.d("ActionExecutor", "Typing '\$textToType' into: \${targetInput.text}")
            return targetInput.node.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, arguments)
        }
        return false
    }
}
