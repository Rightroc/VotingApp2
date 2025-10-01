package com.example.votingapp

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class OTPVerificationActivity : AppCompatActivity() {

    private val ioScope = CoroutineScope(Dispatchers.IO)
    private lateinit var btnVerify: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_otp_verification)

        val vin = intent.getStringExtra("vin") ?: ""
        val phone = intent.getStringExtra("phone") ?: ""

        val etOtp = findViewById<EditText>(R.id.etOtp)
        btnVerify = findViewById<Button>(R.id.btnVerify)
        val tvPhone = findViewById<TextView>(R.id.tvPhone)

        tvPhone.text = "Enter OTP sent to: $phone"

        btnVerify.setOnClickListener {
            val otp = etOtp.text.toString()
            if (otp.isEmpty()) {
                Toast.makeText(this, "Please enter OTP", Toast.LENGTH_SHORT).show()
            } else {
                btnVerify.isEnabled = false
                btnVerify.text = "Verifying..."

                ioScope.launch {
                    // Use REAL Firebase verification - MAKE SURE THIS FUNCTION NAME MATCHS
                    val isValid = FirebaseHelper.verifyOtpAndActivateUser(vin, otp)
                    runOnUiThread {
                        if (isValid) {
                            Toast.makeText(this@OTPVerificationActivity, "Verification successful!", Toast.LENGTH_SHORT).show()
                            finish() // Go back to login
                        } else {
                            Toast.makeText(this@OTPVerificationActivity, "Invalid OTP", Toast.LENGTH_SHORT).show()
                            resetVerifyButton()
                        }
                    }
                }
            }
        }
    }

    private fun resetVerifyButton() {
        btnVerify.isEnabled = true
        btnVerify.text = "Verify"
    }
}