package com.example.quiz1

import android.app.DatePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Patterns
import android.view.MenuItem
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

class RegistrationActivity : AppCompatActivity() {

    private var selectedImageUri: Uri? = null
    private val calendar = Calendar.getInstance()

    // Activity Result Launcher for image picker
    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            selectedImageUri = uri
            findViewById<ImageView>(R.id.ivProfileImage).setImageURI(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registration)

        // Setup Toolbar back button
        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbarReg)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // View references
        val tilFullName = findViewById<TextInputLayout>(R.id.tilFullName)
        val etFullName = findViewById<TextInputEditText>(R.id.etFullName)

        val tilPhone = findViewById<TextInputLayout>(R.id.tilPhone)
        val etPhone = findViewById<TextInputEditText>(R.id.etPhone)

        val tilEmail = findViewById<TextInputLayout>(R.id.tilEmail)
        val etEmail = findViewById<TextInputEditText>(R.id.etEmail)

        val spEventType = findViewById<Spinner>(R.id.spEventType)

        val tilEventDate = findViewById<TextInputLayout>(R.id.tilEventDate)
        val etEventDate = findViewById<TextInputEditText>(R.id.etEventDate)
        val btnPickDate = findViewById<Button>(R.id.btnPickDate)

        val rgGender = findViewById<RadioGroup>(R.id.rgGender)
        val btnSelectImage = findViewById<Button>(R.id.btnSelectImage)
        val cbTerms = findViewById<CheckBox>(R.id.cbTerms)
        val btnSubmit = findViewById<Button>(R.id.btnSubmit)

        // Setup Date Selection
        val dateSetListener = DatePickerDialog.OnDateSetListener { _, year, month, dayOfMonth ->
            calendar.set(Calendar.YEAR, year)
            calendar.set(Calendar.MONTH, month)
            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
            
            val format = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            etEventDate.setText(format.format(calendar.time))
            tilEventDate.error = null
        }

        val showDatePicker = {
            DatePickerDialog(
                this,
                dateSetListener,
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        etEventDate.setOnClickListener { showDatePicker() }
        btnPickDate.setOnClickListener { showDatePicker() }

        // Setup Image Selection
        btnSelectImage.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        // Submit Button Click
        btnSubmit.setOnClickListener {
            // Reset errors
            tilFullName.error = null
            tilPhone.error = null
            tilEmail.error = null
            tilEventDate.error = null

            // Values
            val name = etFullName.text.toString().trim()
            val phone = etPhone.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val eventType = spEventType.selectedItem.toString()
            val eventDate = etEventDate.text.toString().trim()
            val selectedGenderId = rgGender.checkedRadioButtonId
            val termsAccepted = cbTerms.isChecked

            // Validations
            var isValid = true

            if (name.isEmpty()) {
                tilFullName.error = "Name is required"
                isValid = false
            } else if (name.length < 3) {
                tilFullName.error = "Name must be at least 3 characters"
                isValid = false
            }

            val phoneRegex = Regex("^\\+?[0-9]{10,13}$")
            if (phone.isEmpty()) {
                tilPhone.error = "Phone number is required"
                isValid = false
            } else if (!phoneRegex.matches(phone)) {
                tilPhone.error = "Enter a valid phone number (10-13 digits)"
                isValid = false
            }

            if (email.isEmpty()) {
                tilEmail.error = "Email address is required"
                isValid = false
            } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                tilEmail.error = "Enter a valid email address"
                isValid = false
            }

            if (spEventType.selectedItemPosition == 0) {
                Toast.makeText(this, "Please select an Event Type", Toast.LENGTH_SHORT).show()
                isValid = false
            }

            if (eventDate.isEmpty()) {
                tilEventDate.error = "Event date is required"
                isValid = false
            }

            if (selectedGenderId == -1) {
                Toast.makeText(this, "Please select a Gender", Toast.LENGTH_SHORT).show()
                isValid = false
            }

            if (selectedImageUri == null) {
                Toast.makeText(this, "Please select a Profile/Event image", Toast.LENGTH_SHORT).show()
                isValid = false
            }

            if (!termsAccepted) {
                Toast.makeText(this, "You must accept the Terms and Conditions", Toast.LENGTH_SHORT).show()
                isValid = false
            }

            if (isValid) {
                // Get gender text
                val genderRadioButton = findViewById<RadioButton>(selectedGenderId)
                val gender = genderRadioButton.text.toString()

                // Show confirmation Alert Dialog
                MaterialAlertDialogBuilder(this)
                    .setTitle("Confirm Registration")
                    .setMessage("Do you want to submit your registration with these details?\n\nName: $name\nEvent: $eventType\nDate: $eventDate")
                    .setPositiveButton("Confirm") { _, _ ->
                        // Save image to cache
                        val imagePath = selectedImageUri?.let { saveImageToCache(it) } ?: ""

                        // Transition to confirmation screen
                        val intent = Intent(this, ConfirmationActivity::class.java).apply {
                            putExtra("NAME", name)
                            putExtra("PHONE", phone)
                            putExtra("EMAIL", email)
                            putExtra("EVENT_TYPE", eventType)
                            putExtra("EVENT_DATE", eventDate)
                            putExtra("GENDER", gender)
                            putExtra("IMAGE_PATH", imagePath)
                        }
                        startActivity(intent)
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        }
    }

    private fun saveImageToCache(uri: Uri): String {
        return try {
            val inputStream = contentResolver.openInputStream(uri)
            val file = File(cacheDir, "temp_profile.jpg")
            val outputStream = FileOutputStream(file)
            inputStream?.use { input ->
                outputStream.use { output ->
                    input.copyTo(output)
                }
            }
            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            ""
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
