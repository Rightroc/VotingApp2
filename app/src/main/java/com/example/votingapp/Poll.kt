package com.example.votingapp

data class Poll(
    val id: String = "",
    val question: String = "",
    val options: Map<String, Int> = mapOf(), // option name to vote count
    val totalVotes: Int = 0
) {
    // Helper function to get sorted options by votes
    fun getSortedOptions(): List<Pair<String, Int>> {
        return options.entries.sortedByDescending { it.value }.map { it.key to it.value }
    }
}