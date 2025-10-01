package com.example.votingapp

data class ElectionResult(
    val candidateName: String,
    val party: String,
    val voteCount: Int,
    val color: Int // Color resource for the bar
)