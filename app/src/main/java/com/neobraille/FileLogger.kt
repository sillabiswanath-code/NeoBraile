package com.neobraille

import android.content.Context
import android.os.Environment
import android.util.Log
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FileLogger(private val context: Context) {
    private val fileName: String

    init {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        fileName = "session_$timeStamp.txt"
    }

    fun log(message: String) {
        try {
            val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "NeoBraille")
            if (!dir.exists()) {
                dir.mkdirs()
            }
            val logFile = File(dir, fileName)
            FileOutputStream(logFile, true).use {
                val timestamp = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
                it.write("[$timestamp] $message\n".toByteArray())
            }
            Log.d("NeoBrailleLogger", message)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
