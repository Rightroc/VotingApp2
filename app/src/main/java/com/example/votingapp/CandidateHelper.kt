// CandidateHelper.kt
package com.example.votingapp

object CandidateHelper {

    fun getCandidates(electionType: String): List<Candidate> {
        return when (electionType) {
            "presidential" -> getPresidentialCandidates()
            "national" -> getNationalAssemblyCandidates()
            "governorship" -> getGovernorshipCandidates()
            else -> emptyList()
        }
    }

    private fun getPresidentialCandidates(): List<Candidate> {
        return listOf(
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
            Candidate(11, "Chike Ukaegbu", "AAP", R.drawable.candidate_pres_11_chike_ukaegbu, R.drawable.aap_flag, "presidential")
        )
    }

    private fun getNationalAssemblyCandidates(): List<Candidate> {
        return listOf(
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
            Candidate(22, "Ben Murray-Bruce", "SDP", R.drawable.candidate_nat_11_ben_murray_bruce, R.drawable.sdp_flag, "national")
        )
    }

    private fun getGovernorshipCandidates(): List<Candidate> {
        return listOf(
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
    }
}