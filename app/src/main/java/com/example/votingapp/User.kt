package com.example.votingapp

data class User(
    val id: String = "", // Will be the document ID (VIN)
    val fullName: String = "",
    val vin: String = "",
    val phone: String = "",
    val password: String = "", // In a real app, this should be hashed!
    val isVerified: Boolean = false
)