package com.neobraille

import android.content.Context
import android.content.SharedPreferences

class MemoryManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("NeoBrailleMemory", Context.MODE_PRIVATE)

    fun saveUserData(name: String?, email: String?, phone: String?) {
        prefs.edit().apply {
            name?.let { putString("USER_NAME", it) }
            email?.let { putString("USER_EMAIL", it) }
            phone?.let { putString("USER_PHONE", it) }
            apply()
        }
    }

    // Determine what field might be requested based on the input prompt text
    fun getSavedValueForPrompt(promptContext: String): String? {
        val lower = promptContext.lowercase()
        return when {
            lower.contains("name") -> prefs.getString("USER_NAME", null)
            lower.contains("email") -> prefs.getString("USER_EMAIL", null)
            lower.contains("phone") -> prefs.getString("USER_PHONE", null)
            else -> null
        }
    }
    
    fun setLastFilled(value: String) {
        prefs.edit().putString("LAST_FILLED", value).apply()
    }
}
