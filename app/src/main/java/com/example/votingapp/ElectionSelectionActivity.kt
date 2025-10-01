package com.example.votingapp

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import kotlin.random.Random

// Replace the existing Candidate data class in ElectionSelectionActivity.kt
data class Candidate(
    val id: Int,
    val name: String,
    val party: String,
    val photoResId: Int, // Resource ID for candidate photo
    val partyFlagResId: Int, // Resource ID for party flag
    val electionType: String
)

class ElectionSelectionActivity : AppCompatActivity() {

    private lateinit var handler: Handler
    private var isSimulating = false
    private var totalVotesToSimulate = 7000
    private var votesSimulated = 0
    private val db = FirebaseFirestore.getInstance()
    private var selectedElectionType: String = "presidential" // Default election type

    // ✅ Define all candidates with all required parameters
    private val allCandidates = listOf(
        // Presidential (11 candidates)
        Candidate(1, "Bola Ahmed Tinubu", "APC", R.drawable.candidate_pres_1_bola_tinubu, R.drawable.apc_flag, "presidential"),
        Candidate(2, "Atiku Abubakar", "PDP", R.drawable.candidate_pres_2_atiku, R.drawable.pdp_flag, "presidential"),
        Candidate(3, "Peter Obi", "LP", R.drawable.candidate_pres_3_peter_obi, R.drawable.lp_flag, "presidential"),
        Candidate(4, "Rabiu Kwankwaso", "NNPP", R.drawable.candidate_pres_4_rabiu_kwankwaso, R.drawable.nnpp_flag, "presidential"),
        Candidate(5, "Omoyele Sowore", "AAC", R.drawable.candidate_pres_5_omoyele_sowore, R.drawable.aac_flag, "presidential"),
        Candidate(6, "Kingsley Moghalu", "ADC", R.drawable.candidate_pres_6_kingsley_moghalu, R.drawable.adc_flag, "presidential"),
        Candidate(7, "Yele Sowore", "SDP", R.drawable.candidate_pres_7_yele_sowore, R.drawable.sdp_flag, "presidential"),
        Candidate(8, "Fela Durotoye", "ANN", R.drawable.candidate_pres_8_fela_durotoye, R.drawable.ann_flag, "presidential"),
        Candidate(9, "Tope Fasua", "ANRP", R.drawable.candidate_pres_9_tope_fasua, R.drawable.anrp_flag, "presidential"),
        Candidate(10, "Ahmed Buhari", "SNP", R.drawable.candidate_pres_10_ahmed_buhari, R.drawable.snp_flag, "presidential"),
        Candidate(11, "Chike Ukaegbu", "AAP", R.drawable.candidate_pres_11_chike_ukaegbu, R.drawable.aap_flag, "presidential"),

        // National Assembly (11 candidates)
        Candidate(12, "Ahmed Lawan", "APC", R.drawable.candidate_nat_1_lawan, R.drawable.apc_flag, "national"),
        Candidate(13, "Bukola Saraki", "PDP", R.drawable.candidate_nat_2_saraki, R.drawable.pdp_flag, "national"),
        Candidate(14, "Ike Ekweremadu", "PDP", R.drawable.candidate_nat_3_ekweremadu, R.drawable.pdp_flag, "national"),
        Candidate(15, "Ovie Omo-Agege", "APC", R.drawable.candidate_nat_4_ovie_omo_agege, R.drawable.apc_flag, "national"),
        Candidate(16, "Enyinnaya Abaribe", "YPP", R.drawable.candidate_nat_5_enyinnaya_abaribe, R.drawable.ypp_flag, "national"),
        Candidate(17, "Ali Ndume", "APC", R.drawable.candidate_nat_6_ali_ndume, R.drawable.apc_flag, "national"),
        Candidate(18, "Biodun Olujimi", "PDP", R.drawable.candidate_nat_7_biodun_olujimi, R.drawable.pdp_flag, "national"),
        Candidate(19, "Uche Ekwunife", "APGA", R.drawable.candidate_nat_8_uche_ekwunife, R.drawable.apga_flag, "national"),
        Candidate(20, "Rochas Okorocha", "AA", R.drawable.candidate_nat_9_rochas_okorocha, R.drawable.aa_flag, "national"),
        Candidate(21, "Gbenga Daniel", "ADC", R.drawable.candidate_nat_10_gbenga_daniel, R.drawable.adc_flag, "national"),
        Candidate(22, "Ben Murray-Bruce", "SDP", R.drawable.candidate_nat_11_ben_murray_bruce, R.drawable.sdp_flag, "national"),

        // Governorship (11 candidates)
        Candidate(23, "Babajide Sanwo-Olu", "APC", R.drawable.candidate_gov_1_sanwoolu, R.drawable.apc_flag, "governorship"),
        Candidate(24, "Charles Soludo", "APGA", R.drawable.candidate_gov_2_soludo, R.drawable.apga_flag, "governorship"),
        Candidate(25, "Nyesom Wike", "PDP", R.drawable.candidate_gov_3_wike, R.drawable.pdp_flag, "governorship"),
        Candidate(26, "Dapo Abiodun", "APC", R.drawable.candidate_gov_4_dapo_abiodun, R.drawable.apc_flag, "governorship"),
        Candidate(27, "Alex Otti", "LP", R.drawable.candidate_gov_5_alex_otti, R.drawable.lp_flag, "governorship"),
        Candidate(28, "Uba Sani", "APC", R.drawable.candidate_gov_6_uba_sani, R.drawable.apc_flag, "governorship"),
        Candidate(29, "Peter Mbah", "PDP", R.drawable.candidate_gov_7_peter_mbah, R.drawable.pdp_flag, "governorship"),
        Candidate(30, "Hyacinth Alia", "APC", R.drawable.candidate_gov_8_hyacinth_alia, R.drawable.apc_flag, "governorship"),
        Candidate(31, "Umo Eno", "PDP", R.drawable.candidate_gov_9_umo_eno, R.drawable.pdp_flag, "governorship"),
        Candidate(32, "Babagana Zulum", "APC", R.drawable.candidate_gov_10_babagana_zulum, R.drawable.apc_flag, "governorship"),
        Candidate(33, "Seyi Makinde", "PDP", R.drawable.candidate_gov_11_seyi_makinde, R.drawable.pdp_flag, "governorship")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_election_selection)

        val userVin = intent.getStringExtra("vin") ?: ""
        val tvWelcome = findViewById<TextView>(R.id.tvWelcome)
        val spinnerElection = findViewById<Spinner>(R.id.spinnerElectionType)
        val btnConfirm = findViewById<Button>(R.id.btnConfirmElection)
        val btnStartSimulation = findViewById<Button>(R.id.btnStartSimulation)
        val btnStopSimulation = findViewById<Button>(R.id.btnStopSimulation)
        val btnViewResults = findViewById<Button>(R.id.btnViewResults)
        val tvSimulationStatus = findViewById<TextView>(R.id.tvSimulationStatus)

        handler = Handler(Looper.getMainLooper())

        tvWelcome.text = "Welcome, Voter!\nVIN: ${userVin.take(3)}***${userVin.takeLast(3)}"
        tvSimulationStatus.text = "Simulation: Ready\nVotes: 0/$totalVotesToSimulate"

        // Setup election types dropdown
        val electionTypes = arrayOf(
            "Select Election Type",
            "Presidential Election",
            "National Assembly Election",
            "Governorship Election"
        )

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, electionTypes)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerElection.adapter = adapter

        btnConfirm.setOnClickListener {
            val selectedPosition = spinnerElection.selectedItemPosition
            if (selectedPosition == 0) {
                Toast.makeText(this, "Please select an election type", Toast.LENGTH_SHORT).show()
            } else {
                selectedElectionType = when (selectedPosition) {
                    1 -> "presidential"
                    2 -> "national"
                    3 -> "governorship"
                    else -> ""
                }
                val electionTitle = electionTypes[selectedPosition]
                startCandidatesActivity(selectedElectionType, electionTitle, userVin)
            }
        }

        // Simulation controls
        btnStartSimulation.setOnClickListener { startVoteSimulation() }
        btnStopSimulation.setOnClickListener { stopVoteSimulation() }

        // View results without voting
        btnViewResults.setOnClickListener {
            val selectedPosition = spinnerElection.selectedItemPosition
            if (selectedPosition == 0) {
                Toast.makeText(this, "Please select an election type first", Toast.LENGTH_SHORT).show()
            } else {
                selectedElectionType = when (selectedPosition) {
                    1 -> "presidential"
                    2 -> "national"
                    3 -> "governorship"
                    else -> ""
                }
                val electionTitle = electionTypes[selectedPosition]
                viewResultsWithoutVoting(selectedElectionType, electionTitle, userVin)
            }
        }
    }

    private fun startVoteSimulation() {
        if (isSimulating) return

        isSimulating = true
        votesSimulated = 0
        Toast.makeText(this, "Vote simulation started (10 votes/10 secs)", Toast.LENGTH_SHORT).show()

        val tvSimulationStatus = findViewById<TextView>(R.id.tvSimulationStatus)
        tvSimulationStatus.text = "Simulation: Running\nVotes: 0/$totalVotesToSimulate"

        // Start simulation at 10 votes per 10 seconds (10000ms interval)
        handler.postDelayed(simulationRunnable, 10000)
    }

    private fun stopVoteSimulation() {
        isSimulating = false
        handler.removeCallbacks(simulationRunnable)
        Toast.makeText(this, "Vote simulation stopped", Toast.LENGTH_SHORT).show()

        val tvSimulationStatus = findViewById<TextView>(R.id.tvSimulationStatus)
        tvSimulationStatus.text = "Simulation: Stopped\nVotes: $votesSimulated/$totalVotesToSimulate"
    }

    private val simulationRunnable = object : Runnable {
        override fun run() {
            if (isSimulating && votesSimulated < totalVotesToSimulate) {
                // Add 10 votes per execution (10 votes per 10 seconds)
                addBatchVotes(10)

                // Schedule next batch after 10 seconds
                handler.postDelayed(this, 10000)
            }
        }
    }

    private fun addBatchVotes(batchSize: Int) {
        val candidatePool = allCandidates.filter { it.electionType == selectedElectionType }
        if (candidatePool.isEmpty()) return

        for (i in 1..batchSize) {
            if (votesSimulated >= totalVotesToSimulate) return

            // Randomly select a candidate
            val candidate = candidatePool.random()

            val fakeUserId = "SIM_${System.currentTimeMillis()}_${votesSimulated}"

            val voteData = hashMapOf(
                "candidateId" to candidate.id,
                "candidateName" to candidate.name,
                "candidateParty" to candidate.party,
                "electionType" to candidate.electionType,
                "userId" to fakeUserId,
                "votedAt" to Timestamp.now()
            )

            // Use batch write for better performance
            db.collection("votes")
                .document("${fakeUserId}_${candidate.electionType}")
                .set(voteData)
                .addOnSuccessListener {
                    votesSimulated++
                    updateSimulationStatus()
                }
                .addOnFailureListener {
                    // Continue even if some writes fail
                    votesSimulated++
                    updateSimulationStatus()
                }
        }
    }

    private fun updateSimulationStatus() {
        runOnUiThread {
            val tvSimulationStatus = findViewById<TextView>(R.id.tvSimulationStatus)
            tvSimulationStatus.text = "Simulation: Running\nVotes: $votesSimulated/$totalVotesToSimulate"

            if (votesSimulated >= totalVotesToSimulate) {
                Toast.makeText(this, "Simulation complete! $totalVotesToSimulate votes added", Toast.LENGTH_LONG).show()
                tvSimulationStatus.text = "Simulation: Complete\nVotes: $votesSimulated/$totalVotesToSimulate"
                isSimulating = false
            }
        }
    }

    // Method to view results without voting
    private fun viewResultsWithoutVoting(electionType: String, electionTitle: String, userVin: String) {
        val intent = Intent(this, ResultsActivity::class.java).apply {
            putExtra("electionType", electionType)
            putExtra("electionTitle", electionTitle)
            putExtra("userVin", userVin)
            putExtra("fromSimulation", true) // Flag to indicate coming from simulation
        }
        startActivity(intent)
    }

    override fun onDestroy() {
        super.onDestroy()
        stopVoteSimulation()
    }

    private fun startCandidatesActivity(electionType: String, electionTitle: String, userVin: String) {
        val intent = Intent(this, CandidatesActivity::class.java).apply {
            putExtra("electionType", electionType)
            putExtra("electionTitle", electionTitle)
            putExtra("userVin", userVin)
        }
        startActivity(intent)
    }
}