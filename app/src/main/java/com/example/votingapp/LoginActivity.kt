package com.example.votingapp

import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.TimeoutCancellationException
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private val ioScope = CoroutineScope(Dispatchers.IO)
    private lateinit var btnLogin: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val etVin = findViewById<EditText>(R.id.etVin)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        btnLogin = findViewById<Button>(R.id.btnLogin)
        val tvRegister = findViewById<TextView>(R.id.tvRegister)
      //  val btnTestLogin = findViewById<Button>(R.id.btnTestLogin)

        // REAL LOGIN BUTTON - Now uses Firebase
        btnLogin.setOnClickListener {
            val vin = etVin.text.toString()
            val password = etPassword.text.toString()

            if (vin.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter VIN and Password", Toast.LENGTH_SHORT).show()
            } else {
                // Show loading state
                btnLogin.isEnabled = false
                btnLogin.text = "Wait a minute..."

                // Check credentials against Firebase
                checkLoginCredentials(vin, password)
            }
        }

        // TEST LOGIN BUTTON - Still uses hardcoded for testing
       // btnTestLogin.setOnClickListener {
           // etVin.setText("12345678901")
           // etPassword.setText("password123")
            // For testing, we'll still use the simple method
          //  loginSuccess("12345678901")
       // }

        // REGISTRATION LINK
        tvRegister.setOnClickListener {
            startActivity(Intent(this, RegistrationActivity::class.java))
        }
    }

    private fun checkLoginCredentials(vin: String, password: String) {
        ioScope.launch {
            try {
                // Add 10-second timeout for login
                val isValid = withTimeout(10000) {
                    FirebaseHelper.checkUserCredentials(vin, password)
                }

                runOnUiThread {
                    if (isValid) {
                        loginSuccess(vin)
                    } else {
                        Toast.makeText(this@LoginActivity, "Invalid credentials", Toast.LENGTH_SHORT).show()
                        resetLoginButton()
                    }
                }
            } catch (e: TimeoutCancellationException) {
                runOnUiThread {
                    Toast.makeText(this@LoginActivity, "Login timeout. Please check your connection.", Toast.LENGTH_SHORT).show()
                    resetLoginButton()
                }
            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(this@LoginActivity, "Login failed: ${e.message}", Toast.LENGTH_SHORT).show()
                    resetLoginButton()
                }
            }
        }
    }

    private fun resetLoginButton() {
        btnLogin.isEnabled = true
        btnLogin.text = "Login"
    }

    private fun loginSuccess(vin: String) {
        Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show()
        val intent = Intent(this, ElectionSelectionActivity::class.java).apply {
            putExtra("vin", vin)
        }
        startActivity(intent)
        finish() // Close login screen
    }
}