package com.example.votingapp

import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

object AuthHelper {
    private val db = Firebase.firestore
    private val ioScope = CoroutineScope(Dispatchers.IO)

    fun verifyUser(vin: String, otp: String, callback: (Boolean, String) -> Unit) {
        ioScope.launch {
            try {
                // Get the pending registration
                val doc = db.collection("pending_registrations").document(vin).get().await()

                if (doc.exists()) {
                    val storedOtp = doc.getString("otp")
                    if (storedOtp == otp) {
                        // OTP matches! Move user to verified collection
                        val userData = doc.data!!
                        db.collection("verified_users").document(vin).set(userData).await()

                        // Delete from pending
                        db.collection("pending_registrations").document(vin).delete().await()

                        callback(true, "Verification successful!")
                    } else {
                        callback(false, "Invalid OTP")
                    }
                } else {
                    callback(false, "User not found")
                }
            } catch (e: Exception) {
                callback(false, "Verification failed: ${e.message}")
            }
        }
    }
}