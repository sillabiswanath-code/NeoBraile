package com.neobraille

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var memoryManager: MemoryManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        memoryManager = MemoryManager(this)

        val btnSettings = findViewById<Button>(R.id.btnSettings)
        btnSettings.setOnClickListener {
            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
        }

        val btnTrigger = findViewById<Button>(R.id.btnTrigger)
        btnTrigger.setOnClickListener {
            val intent = Intent("com.neobraille.TRIGGER_LISTEN")
            intent.setPackage(packageName)
            sendBroadcast(intent)
        }

        val btnSave = findViewById<Button>(R.id.btnSave)
        val etName = findViewById<EditText>(R.id.etName)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPhone = findViewById<EditText>(R.id.etPhone)

        etName.setText(memoryManager.getSavedValueForPrompt("name") ?: "")
        etEmail.setText(memoryManager.getSavedValueForPrompt("email") ?: "")
        etPhone.setText(memoryManager.getSavedValueForPrompt("phone") ?: "")

        btnSave.setOnClickListener {
            memoryManager.saveUserData(
                etName.text.toString(),
                etEmail.text.toString(),
                etPhone.text.toString()
            )
            Toast.makeText(this, "Saved user info to memory", Toast.LENGTH_SHORT).show()
        }
    }
}
