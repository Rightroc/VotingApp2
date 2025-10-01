package com.example.votingapp

import com.google.firebase.Timestamp
import com.google.firebase.firestore.ServerTimestamp

data class Vote(
    val id: String = "", // Will be: "${userId}_${electionType}"
    val userId: String = "", // VIN number
    val electionType: String = "", // "presidential", "national", "governorship"
    val candidateId: Int = 0, // 1, 2, 3
    val candidateName: String = "",
    val candidateParty: String = "",
    @ServerTimestamp val votedAt: Timestamp? = null // Auto-set by Firebase
)
