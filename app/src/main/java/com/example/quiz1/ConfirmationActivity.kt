package com.example.quiz1

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.io.File

class ConfirmationActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_confirmation)

        // Retrieve extras
        val name = intent.getStringExtra("NAME") ?: ""
        val phone = intent.getStringExtra("PHONE") ?: ""
        val email = intent.getStringExtra("EMAIL") ?: ""
        val eventType = intent.getStringExtra("EVENT_TYPE") ?: ""
        val eventDate = intent.getStringExtra("EVENT_DATE") ?: ""
        val gender = intent.getStringExtra("GENDER") ?: ""
        val imagePath = intent.getStringExtra("IMAGE_PATH") ?: ""

        // Populate views
        findViewById<TextView>(R.id.tvConfirmedNameHeader).text = name
        findViewById<TextView>(R.id.tvConfirmedEventHeader).text = "$eventType Attendee"
        findViewById<TextView>(R.id.tvConfirmedPhone).text = phone
        findViewById<TextView>(R.id.tvConfirmedEmail).text = email
        findViewById<TextView>(R.id.tvConfirmedEventType).text = eventType
        findViewById<TextView>(R.id.tvConfirmedEventDate).text = eventDate
        findViewById<TextView>(R.id.tvConfirmedGender).text = gender

        // Load image if path is valid
        if (imagePath.isNotEmpty()) {
            val file = File(imagePath)
            if (file.exists()) {
                findViewById<ImageView>(R.id.ivConfirmedImage).setImageURI(Uri.fromFile(file))
            }
        }

        // Home button
        findViewById<Button>(R.id.btnHome).setOnClickListener {
            // Return to MainActivity and clear stack
            val intent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            startActivity(intent)
            finish()
        }
    }
}
