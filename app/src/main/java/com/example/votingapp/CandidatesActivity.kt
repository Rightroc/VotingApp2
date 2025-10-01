package com.example.votingapp

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class CandidatesActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_candidates)

        val electionType = intent.getStringExtra("electionType") ?: ""
        val electionTitle = intent.getStringExtra("electionTitle") ?: ""
        val userVin = intent.getStringExtra("userVin") ?: ""

        val tvTitle = findViewById<TextView>(R.id.tvTitle)
        val recyclerView = findViewById<RecyclerView>(R.id.candidatesRecyclerView)

        tvTitle.text = electionTitle

        // Get candidates for the election type
        val candidates = CandidateHelper.getCandidates(electionType)

        // Setup RecyclerView
        recyclerView.layoutManager = LinearLayoutManager(this)
        val adapter = CandidatesAdapter(candidates) { candidate ->
            showCandidateProfile(candidate, electionType, userVin)
        }
        recyclerView.adapter = adapter
    }

    private fun showCandidateProfile(candidate: Candidate, electionType: String, userVin: String) {
        val intent = Intent(this, CandidateProfileActivity::class.java).apply {
            putExtra("electionType", electionType)
            putExtra("userVin", userVin)
            putExtra("candidateId", candidate.id)
        }
        startActivity(intent)
    }
}