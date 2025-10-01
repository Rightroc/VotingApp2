package com.example.votingapp

import android.util.Log
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.tasks.await

object FirebaseHelper {
    private val db = Firebase.firestore
    private const val TAG = "FirebaseHelper"

    // Check if user exists and password matches
    suspend fun checkUserCredentials(vin: String, password: String): Boolean {
        return try {
            Log.d(TAG, "Checking credentials for VIN: $vin")
            val document = db.collection("verified_users").document(vin).get().await()
            if (document.exists()) {
                val storedPassword = document.getString("password")
                Log.d(TAG, "User found, password match: ${storedPassword == password}")
                storedPassword == password
            } else {
                Log.d(TAG, "User not found in verified_users")
                false
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error checking credentials: ${e.message}")
            false
        }
    }

    // Register new user (store in pending registrations)
    suspend fun registerUser(fullName: String, vin: String, phone: String, password: String): String {
        return try {
            Log.d(TAG, "Registering user: $vin")
            val otp = (100000..999999).random().toString()

            val userData = hashMapOf(
                "fullName" to fullName,
                "vin" to vin,
                "phone" to phone,
                "password" to password,
                "otp" to otp,
                "isVerified" to false,
                "createdAt" to System.currentTimeMillis()
            )

            db.collection("pending_registrations").document(vin).set(userData).await()
            Log.d(TAG, "Successfully registered in Firebase: $vin")
            otp

        } catch (e: Exception) {
            Log.e(TAG, "Firebase registration failed: ${e.message}")
            throw e
        }
    }

    // Verify OTP and move user to verified collection
    suspend fun verifyOtpAndActivateUser(vin: String, otp: String): Boolean {
        return try {
            Log.d(TAG, "Verifying OTP for: $vin")

            val doc = db.collection("pending_registrations").document(vin).get().await()

            if (doc.exists()) {
                val storedOtp = doc.getString("otp")
                Log.d(TAG, "Stored OTP: $storedOtp, Input OTP: $otp")

                if (storedOtp == otp) {
                    // OTP matches! Move to verified users
                    val userData = doc.data!!
                    db.collection("verified_users").document(vin).set(userData).await()

                    // Delete from pending
                    db.collection("pending_registrations").document(vin).delete().await()

                    Log.d(TAG, "OTP verified successfully")
                    true
                } else {
                    Log.d(TAG, "OTP mismatch")
                    false
                }
            } else {
                Log.d(TAG, "No pending registration found")
                false
            }

        } catch (e: Exception) {
            Log.e(TAG, "OTP verification failed: ${e.message}")
            false
        }
    }

    // FUNCTIONS FOR VOTING AND RESULTS:

    suspend fun saveVote(vote: Vote): Boolean {
        return try {
            Log.d(TAG, "Saving vote: ${vote.id}")

            // Save the vote
            db.collection("votes").document(vote.id).set(vote).await()

            Log.d(TAG, "Vote saved successfully")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error saving vote: ${e.message}")
            false
        }
    }

    suspend fun getLiveResults(electionType: String): List<Pair<String, Int>> {
        return try {
            Log.d(TAG, "Fetching live results for: $electionType")

            // Get all votes for this election
            val snapshot = db.collection("votes")
                .whereEqualTo("electionType", electionType)
                .get()
                .await()

            // Count votes per candidate
            val voteCounts = mutableMapOf<String, Int>()

            for (document in snapshot.documents) {
                val candidateName = document.getString("candidateName") ?: continue
                voteCounts[candidateName] = voteCounts.getOrDefault(candidateName, 0) + 1
            }

            // Convert to sorted list
            voteCounts.entries
                .sortedByDescending { it.value }
                .map { it.key to it.value }
                .also { Log.d(TAG, "Results: $it") }

        } catch (e: Exception) {
            Log.e(TAG, "Error fetching results: ${e.message}")
            emptyList()
        }
    }
    // Add to FirebaseHelper.kt
    suspend fun getLiveResultsOptimized(electionType: String): List<Pair<String, Int>> {
        return try {
            Log.d(TAG, "Fetching optimized live results for: $electionType")

            // Use aggregation query for better performance
            val snapshot = db.collection("votes")
                .whereEqualTo("electionType", electionType)
                .get()
                .await()

            // Use grouping for faster counting
            val results = snapshot.documents
                .groupingBy { it.getString("candidateName") ?: "Unknown" }
                .eachCount()
                .toList()
                .sortedByDescending { it.second }

            Log.d(TAG, "Optimized results: $results")
            results

        } catch (e: Exception) {
            Log.e(TAG, "Error fetching optimized results: ${e.message}")
            emptyList()
        }
    }

    // Helper function to get candidate info based on election type
    // Add to FirebaseHelper.kt
    fun getCandidateInfo(electionType: String, candidateId: Int): Triple<String, String, Int> {
        return when (electionType) {
            "presidential" -> when (candidateId) {
                1 -> Triple("Bola Ahmed Tinubu", "APC", R.drawable.candidate_pres_1_bola_tinubu)
                2 -> Triple("Atiku Abubakar", "PDP", R.drawable.candidate_pres_2_atiku)
                3 -> Triple("Peter Obi", "LP", R.drawable.candidate_pres_3_peter_obi)
                4 -> Triple("Rabiu Kwankwaso", "NNPP", R.drawable.candidate_pres_4_rabiu_kwankwaso)
                5 -> Triple("Omoyele Sowore", "AAC", R.drawable.candidate_pres_5_omoyele_sowore)
                6 -> Triple("Kingsley Moghalu", "ADC", R.drawable.candidate_pres_6_kingsley_moghalu)
                7 -> Triple("Yele Sowore", "SDP", R.drawable.candidate_pres_7_yele_sowore)
                8 -> Triple("Fela Durotoye", "ANN", R.drawable.candidate_pres_8_fela_durotoye)
                9 -> Triple("Tope Fasua", "ANRP", R.drawable.candidate_pres_9_tope_fasua)
                10 -> Triple("Ahmed Buhari", "SNP", R.drawable.candidate_pres_10_ahmed_buhari)
                11 -> Triple("Chike Ukaegbu", "AAP", R.drawable.candidate_pres_11_chike_ukaegbu)
                else -> Triple("Unknown", "Unknown", R.drawable.placeholder_candidate)
            }
            "national" -> when (candidateId) {
                12 -> Triple("Ahmed Lawan", "APC", R.drawable.candidate_nat_1_lawan)
                13 -> Triple("Bukola Saraki", "PDP", R.drawable.candidate_nat_2_saraki)
                14 -> Triple("Ike Ekweremadu", "PDP", R.drawable.candidate_nat_3_ekweremadu)
                15 -> Triple("Ovie Omo-Agege", "APC", R.drawable.candidate_nat_4_ovie_omo_agege)
                16 -> Triple("Enyinnaya Abaribe", "YPP", R.drawable.candidate_nat_5_enyinnaya_abaribe)
                17 -> Triple("Ali Ndume", "APC", R.drawable.candidate_nat_6_ali_ndume)
                18 -> Triple("Biodun Olujimi", "PDP", R.drawable.candidate_nat_7_biodun_olujimi)
                19 -> Triple("Uche Ekwunife", "APGA", R.drawable.candidate_nat_8_uche_ekwunife)
                20 -> Triple("Rochas Okorocha", "AA", R.drawable.candidate_nat_9_rochas_okorocha)
                21 -> Triple("Gbenga Daniel", "ADC", R.drawable.candidate_nat_10_gbenga_daniel)
                22 -> Triple("Ben Murray-Bruce", "SDP", R.drawable.candidate_nat_11_ben_murray_bruce)
                else -> Triple("Unknown", "Unknown", R.drawable.placeholder_candidate)
            }
            "governorship" -> when (candidateId) {
                23 -> Triple("Babajide Sanwo-Olu", "APC", R.drawable.candidate_gov_1_sanwoolu)
                24 -> Triple("Charles Soludo", "APGA", R.drawable.candidate_gov_2_soludo)
                25 -> Triple("Nyesom Wike", "PDP", R.drawable.candidate_gov_3_wike)
                26 -> Triple("Dapo Abiodun", "APC", R.drawable.candidate_gov_4_dapo_abiodun)
                27 -> Triple("Alex Otti", "LP", R.drawable.candidate_gov_5_alex_otti)
                28 -> Triple("Uba Sani", "APC", R.drawable.candidate_gov_6_uba_sani)
                29 -> Triple("Peter Mbah", "PDP", R.drawable.candidate_gov_7_peter_mbah)
                30 -> Triple("Hyacinth Alia", "APC", R.drawable.candidate_gov_8_hyacinth_alia)
                31 -> Triple("Umo Eno", "PDP", R.drawable.candidate_gov_9_umo_eno)
                32 -> Triple("Babagana Zulum", "APC", R.drawable.candidate_gov_10_babagana_zulum)
                33 -> Triple("Seyi Makinde", "PDP", R.drawable.candidate_gov_11_seyi_makinde)
                else -> Triple("Unknown", "Unknown", R.drawable.placeholder_candidate)
            }
            else -> Triple("Unknown", "Unknown", R.drawable.placeholder_candidate)
        }
    }
}