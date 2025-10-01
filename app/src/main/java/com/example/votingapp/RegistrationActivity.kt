package com.example.votingapp

import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.TimeoutCancellationException
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class RegistrationActivity : AppCompatActivity() {

    private val ioScope = CoroutineScope(Dispatchers.IO)
    private lateinit var btnRegister: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registration)

        val etFullName = findViewById<EditText>(R.id.etFullName)
        val etVin = findViewById<EditText>(R.id.etVin)
        val etPhone = findViewById<EditText>(R.id.etPhone)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val etConfirmPassword = findViewById<EditText>(R.id.etConfirmPassword)
        btnRegister = findViewById<Button>(R.id.btnRegister)
        val tvLogin = findViewById<TextView>(R.id.tvLogin)

        btnRegister.setOnClickListener {
            val fullName = etFullName.text.toString().trim()
            val vin = etVin.text.toString().trim()
            val phone = etPhone.text.toString().trim()
            val password = etPassword.text.toString()
            val confirmPassword = etConfirmPassword.text.toString()

            if (validateInput(fullName, vin, phone, password, confirmPassword)) {
                showLoading()
                registerUser(fullName, vin, phone, password)
            }
        }

        tvLogin.setOnClickListener {
            finish()
        }
    }

    private fun registerUser(fullName: String, vin: String, phone: String, password: String) {
        ioScope.launch {
            try {
                // Add 15-second timeout for registration
                val otp = withTimeout(15000) {
                    FirebaseHelper.registerUser(fullName, vin, phone, password)
                }

                runOnUiThread {
                    showSuccess(otp, vin, phone)
                }
            } catch (e: TimeoutCancellationException) {
                runOnUiThread {
                    showError("Registration timeout. Please check your internet connection and try again.")
                }
            } catch (e: Exception) {
                Log.e("Registration", "Registration error: ${e.message}")
                runOnUiThread {
                    showError("Registration failed: ${e.message ?: "Unknown error"}")
                }
            }
        }
    }

    private fun showLoading() {
        btnRegister.isEnabled = false
        btnRegister.text = "Registering..."
    }

    private fun showSuccess(otp: String, vin: String, phone: String) {
        Toast.makeText(this, "OTP sent: $otp", Toast.LENGTH_LONG).show()
        val intent = Intent(this, OTPVerificationActivity::class.java).apply {
            putExtra("vin", vin)
            putExtra("phone", phone)
        }
        startActivity(intent)
        resetButton()
    }

    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
        resetButton()
    }

    private fun resetButton() {
        btnRegister.isEnabled = true
        btnRegister.text = "Register"
    }

    private fun validateInput(fullName: String, vin: String, phone: String, password: String, confirmPassword: String): Boolean {
        if (fullName.isEmpty() || vin.isEmpty() || phone.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return false
        }

        if (password != confirmPassword) {
            Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
            return false
        }

        if (vin.length != 11) {
            Toast.makeText(this, "VIN must be 11 digits", Toast.LENGTH_SHORT).show()
            return false
        }

        if (phone.length != 11) {
            Toast.makeText(this, "Phone must be 11 digits", Toast.LENGTH_SHORT).show()
            return false
        }

        return true
    }
}