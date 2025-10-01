package com.example.votingapp

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.appcompat.app.AlertDialog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.TimeoutCancellationException

class CandidateProfileActivity : AppCompatActivity() {

    private lateinit var tvCandidateName: TextView
    private lateinit var tvCandidateParty: TextView
    private lateinit var tvCandidateBio: TextView
    private lateinit var tvCandidateManifesto: TextView
    private lateinit var ivCandidatePhoto: ImageView
    private lateinit var ivPartyLogo: ImageView
    private lateinit var btnVote: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var contentLayout: ConstraintLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_candidate_profile)

        tvCandidateName = findViewById(R.id.tvCandidateName)
        tvCandidateParty = findViewById(R.id.tvCandidateParty)
        tvCandidateBio = findViewById(R.id.tvCandidateBio)
        tvCandidateManifesto = findViewById(R.id.tvCandidateManifesto)
        ivCandidatePhoto = findViewById(R.id.ivCandidatePhoto)
        ivPartyLogo = findViewById(R.id.ivPartyLogo)
        btnVote = findViewById(R.id.btnVote)
        progressBar = findViewById(R.id.progressBar)
        contentLayout = findViewById(R.id.contentLayout)

        val electionType = intent.getStringExtra("electionType") ?: ""
        val candidateId = intent.getIntExtra("candidateId", 1)
        val userVin = intent.getStringExtra("userVin") ?: ""

        showLoading(true)
        loadCandidateData(candidateId, electionType, userVin)

        btnVote.setOnClickListener {
            AlertDialog.Builder(this@CandidateProfileActivity)
                .setTitle("Confirm Vote")
                .setMessage("Do you really want to vote for ${tvCandidateName.text}?")
                .setPositiveButton("Yes") { dialog, _ ->
                    showVoteLoading(true)
                    showVoteConfirmation(candidateId, electionType, userVin)
                    dialog.dismiss()
                }
                .setNegativeButton("No") { dialog, _ ->
                    dialog.dismiss()
                }
                .show()
        }
    }

    private fun loadCandidateData(candidateId: Int, electionType: String, userVin: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                withTimeout(10000) {
                    kotlinx.coroutines.delay(500)

                    runOnUiThread {
                        val (name, party, bio, manifesto, imageResId, partyLogoResId) = getCandidateInfo(electionType, candidateId)

                        tvCandidateName.text = name
                        tvCandidateParty.text = party
                        tvCandidateBio.text = bio
                        tvCandidateManifesto.text = manifesto
                        ivCandidatePhoto.setImageResource(imageResId)
                        ivPartyLogo.setImageResource(partyLogoResId)
                        showLoading(false)
                    }
                }
            } catch (e: TimeoutCancellationException) {
                runOnUiThread {
                    showLoading(false)
                    Toast.makeText(this@CandidateProfileActivity, "Request timeout. Please check your connection.", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                runOnUiThread {
                    showLoading(false)
                    Toast.makeText(this@CandidateProfileActivity, "Failed to load data", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun getCandidateInfo(electionType: String, candidateId: Int): Sextuple<String, String, String, String, Int, Int> {
        return when (electionType) {
            "presidential" -> when (candidateId) {
                1 -> Sextuple(
                    "Bola Ahmed Tinubu",
                    "All Progressives Congress (APC)",
                    "Former Governor of Lagos State. Political strategist with experience in governance and economic development.",
                    "Manifesto: My administration will build a resilient, inclusive economy by diversifying growth beyond oil into agriculture, light manufacturing, and the digital sector. We will accelerate infrastructure renewal—roads, rail, ports, power—through transparent public–private partnerships that create decent jobs. National security will be reinforced via intelligence-led operations, better pay and equipment for security personnel, and community policing that restores trust at the grassroots. Youth opportunity is central: innovation hubs, apprenticeship programs, and access-to-finance schemes will help young entrepreneurs scale ideas into businesses. We will strengthen basic healthcare and education with better funding, accountability, and technology-enabled delivery, while expanding social protection for the most vulnerable. Governance will be anchored on data-driven planning, open budgeting, and zero tolerance for corruption.",
                    R.drawable.candidate_pres_1_bola_tinubu,
                    R.drawable.apc_flag
                )
                2 -> Sextuple(
                    "Atiku Abubakar",
                    "Peoples Democratic Party (PDP)",
                    "Former Vice President of Nigeria. Businessman and advocate for education and economic reform.",
                    "Manifesto: I will pursue a jobs-first strategy anchored on industrial revival, competitive exports, and SME financing so that every family can earn a dignified income. Education reform will modernize curricula, improve teacher training, and expand digital learning so our youth can compete globally. Healthcare will be scaled through primary health centers, health insurance coverage, and upgraded tertiary hospitals. Security institutions will be reformed for efficiency and accountability, integrating better border control and community intelligence. I will deepen federalism by devolving responsibilities and resources so states can drive development according to their strengths. Transparency, rule of law, and an independent civil service will guide every policy decision.",
                    R.drawable.candidate_pres_2_atiku,
                    R.drawable.pdp_flag
                )
                3 -> Sextuple(
                    "Peter Obi",
                    "Labour Party (LP)",
                    "Former Governor of Anambra State. Known for economic prudence and youth empowerment initiatives.",
                    "Manifesto: We will run a lean, efficient government that directs savings to education, health, and security where they matter most to citizens. My plan prioritizes support for SMEs, creative industries, and agribusiness to create millions of decent jobs and reduce poverty sustainably. We will strengthen institutions to block leakages and publish open data so citizens can hold leaders accountable. Young people will benefit from vocational training, tech talent accelerators, and access to seed funding to build the next generation of Nigerian companies. Power supply will improve through a balanced energy mix and distribution reforms, while climate-smart agriculture and reforestation protect the environment. Every project will be measured by clear outcomes and value for money.",
                    R.drawable.candidate_pres_3_peter_obi,
                    R.drawable.lp_flag
                )
                4 -> Sextuple(
                    "Rabiu Kwankwaso",
                    "New Nigeria Peoples Party (NNPP)",
                    "Former Governor of Kano State. Education advocate and political reformer with focus on northern development.",
                    "Manifesto: I will prioritize education reform with free primary education, teacher training programs, and modern school infrastructure. Economic development will focus on agriculture, SMEs, and industrial growth in northern states. Security will be strengthened through community policing and youth engagement programs. Healthcare access will be expanded with primary health centers in rural areas. We will promote unity and reduce regional disparities through equitable resource allocation. Infrastructure development, particularly roads and electricity, will receive priority attention to boost economic activities across the nation.",
                    R.drawable.candidate_pres_4_rabiu_kwankwaso,
                    R.drawable.nnpp_flag
                )
                5 -> Sextuple(
                    "Omoyele Sowore",
                    "African Action Congress (AAC)",
                    "Human rights activist, journalist, and founder of Sahara Reporters. Known for anti-corruption advocacy.",
                    "Manifesto: My administration will launch a comprehensive anti-corruption campaign with independent oversight and citizen participation. We will reform the education system to make it free and compulsory up to secondary level. Healthcare will be revitalized with emphasis on preventive care and universal health coverage. Economic policies will focus on wealth creation, job opportunities for youth, and support for small businesses. Security reforms will include police modernization and community-based security initiatives. We will promote transparency in government spending and ensure accountability at all levels of governance.",
                    R.drawable.candidate_pres_5_omoyele_sowore,
                    R.drawable.aac_flag
                )
                6 -> Sextuple(
                    "Kingsley Moghalu",
                    "African Democratic Congress (ADC)",
                    "Former Deputy Governor of Central Bank of Nigeria. Economist and international development expert.",
                    "Manifesto: I will implement economic reforms to stabilize the currency, control inflation, and attract foreign investment. Education will be transformed through curriculum modernization, technology integration, and vocational training. Healthcare system will be strengthened with emphasis on primary care and health insurance coverage. We will promote entrepreneurship and innovation through startup funding and business incubation centers. Security will be enhanced through intelligence gathering, community policing, and modern equipment for security forces. Governance will be based on meritocracy, transparency, and measurable results.",
                    R.drawable.candidate_pres_6_kingsley_moghalu,
                    R.drawable.adc_flag
                )
                7 -> Sextuple(
                    "Yele Sowore",
                    "Social Democratic Party (SDP)",
                    "Pro-democracy activist and media entrepreneur. Advocate for youth empowerment and good governance.",
                    "Manifesto: We will create millions of jobs through agricultural revolution, manufacturing growth, and digital economy development. Education will be free and compulsory with emphasis on science and technology. Healthcare will be accessible to all through National Health Insurance expansion. Security architecture will be reformed with state police and community involvement. We will fight corruption through institutional reforms and citizen oversight. Infrastructure development will focus on power, transportation, and digital connectivity. Youth and women empowerment will be central to our development agenda.",
                    R.drawable.candidate_pres_7_yele_sowore,
                    R.drawable.sdp_flag
                )
                8 -> Sextuple(
                    "Fela Durotoye",
                    "Alliance for New Nigeria (ANN)",
                    "Leadership expert, motivational speaker, and business consultant. Advocate for youth leadership.",
                    "Manifesto: My vision is to build a new Nigeria with focus on leadership development, value reorientation, and national unity. We will create entrepreneurship opportunities through startup funding and business mentorship programs. Education will be practical and relevant to market needs. Healthcare will be affordable and accessible through public-private partnerships. Security will be community-based with modern technology support. Infrastructure development will prioritize power supply and transportation networks. We will promote Nigerian values and cultural heritage while embracing global best practices.",
                    R.drawable.candidate_pres_8_fela_durotoye,
                    R.drawable.ann_flag
                )
                9 -> Sextuple(
                    "Tope Fasua",
                    "Abundant Nigeria Renewal Party (ANRP)",
                    "Economist, financial analyst, and public policy expert. Founder of Global Analytics Consulting.",
                    "Manifesto: I will implement innovative economic policies to diversify revenue sources, reduce debt, and promote sustainable growth. Education will be restructured to emphasize critical thinking, creativity, and practical skills. Healthcare will be modernized with technology integration and preventive care focus. We will promote agriculture through mechanization, storage facilities, and export opportunities. Security will be intelligence-driven with community participation. Infrastructure development will focus on renewable energy, transportation, and digital infrastructure. Governance will be data-driven and results-oriented.",
                    R.drawable.candidate_pres_9_tope_fasua,
                    R.drawable.anrp_flag
                )
                10 -> Sextuple(
                    "Ahmed Buhari",
                    "Sustainable National Party (SNP)",
                    "Businessman and energy expert. Advocate for sustainable development and environmental protection.",
                    "Manifesto: We will promote sustainable development through environmental protection, renewable energy, and climate change adaptation. Economic policies will focus on green jobs, circular economy, and sustainable agriculture. Education will include environmental studies and sustainability practices. Healthcare will emphasize preventive care and environmental health. Security will include protection of natural resources and environmental assets. Infrastructure development will be environmentally friendly and sustainable. We will promote national unity through equitable development and environmental justice.",
                    R.drawable.candidate_pres_10_ahmed_buhari,
                    R.drawable.snp_flag
                )
                11 -> Sextuple(
                    "Chike Ukaegbu",
                    "Advanced Allied Party (AAP)",
                    "Technology entrepreneur and education advocate. Founder of Startup52 and education technology initiatives.",
                    "Manifesto: I will digitalize government services, promote technology education, and create digital economy opportunities. Education will be technology-driven with emphasis on STEM and digital literacy. Healthcare will utilize telemedicine and digital health records. Economic policies will support tech startups, innovation hubs, and digital infrastructure. Security will leverage technology for surveillance, intelligence, and rapid response. We will promote youth inclusion in governance through technology and innovation. Infrastructure development will focus on broadband connectivity and smart city initiatives.",
                    R.drawable.candidate_pres_11_chike_ukaegbu,
                    R.drawable.aap_flag
                )
                else -> Sextuple("Unknown", "Unknown", "No information available", "No manifesto available", R.drawable.placeholder_candidate, R.drawable.placeholder_flag)
            }
            "national" -> when (candidateId) {
                12 -> Sextuple(
                    "Ahmed Lawan",
                    "All Progressives Congress (APC)",
                    "President of the Senate. Experienced legislator with focus on national development.",
                    "Manifesto: I will strengthen lawmaking to deliver people-centered reforms on jobs, security, and social protection. We will modernize public finance laws to block leakages and ensure value for money in projects. Oversight will be transparent, compelling agencies to meet service standards in health, education, and infrastructure. Constituency development will prioritize skills centers, farm support, and small business grants. I will champion electoral and judicial reforms that deepen democracy and protect citizens' rights. Collaboration with states will drive region-specific solutions that leave no community behind.",
                    R.drawable.candidate_nat_1_lawan,
                    R.drawable.apc_flag
                )
                13 -> Sextuple(
                    "Bukola Saraki",
                    "Peoples Democratic Party (PDP)",
                    "Former Senate President. Medical doctor and advocate for healthcare reform.",
                    "Manifesto: My focus is to pass laws that improve healthcare access, finance hospitals, and retain medical talent. We will expand educational opportunities with scholarships, teacher incentives, and modern learning tools. I will promote economic legislation that unlocks credit for SMEs and attracts investment to manufacturing and agribusiness. Security sector accountability will be enhanced through clear benchmarks and periodic reporting to citizens. Anti-corruption measures will be institutionalized, not personalized, so reforms survive beyond any single administration. I will work across party lines to deliver results for Nigerians everywhere.",
                    R.drawable.candidate_nat_2_saraki,
                    R.drawable.pdp_flag
                )
                14 -> Sextuple(
                    "Ike Ekweremadu",
                    "Peoples Democratic Party (PDP)",
                    "Deputy Senate President. Constitutional lawyer and experienced parliamentarian.",
                    "Manifesto: I will advocate constitutional and electoral reforms that strengthen federalism and improve public service delivery. Laws will encourage private sector participation in infrastructure while protecting consumers and workers. We will prioritize justice sector efficiency so cases are quicker and fairer. Youth development will receive legislative backing for vocational centers, research funding, and innovation clusters. I will support security reforms that improve coordination, intelligence sharing, and human rights compliance. Every bill sponsored will include measurable outcomes and citizen oversight provisions.",
                    R.drawable.candidate_nat_3_ekweremadu,
                    R.drawable.pdp_flag
                )
                15 -> Sextuple(
                    "Ovie Omo-Agege",
                    "All Progressives Congress (APC)",
                    "Deputy President of the Senate. Legal practitioner and experienced legislator.",
                    "Manifesto: I will sponsor bills that promote economic growth, job creation, and youth empowerment. Legislative oversight will ensure efficient implementation of government projects. We will work on electoral reforms to ensure free and fair elections. Constituency development will focus on infrastructure, education, and healthcare facilities. I will advocate for better working conditions and welfare packages for workers. Security legislation will focus on community policing and modern equipment for security agencies. Transparency and accountability will be the hallmark of my legislative agenda.",
                    R.drawable.candidate_nat_4_ovie_omo_agege,
                    R.drawable.apc_flag
                )
                16 -> Sextuple(
                    "Enyinnaya Abaribe",
                    "Young Progressives Party (YPP)",
                    "Senator and former Deputy Governor of Abia State. Experienced legislator and advocate for good governance.",
                    "Manifesto: I will focus on legislation that promotes transparency, accountability, and good governance. Economic bills will support small businesses, entrepreneurship, and job creation. Education reforms will ensure quality and access for all Nigerians. Healthcare legislation will focus on primary healthcare and universal health coverage. Security bills will promote community policing and intelligence gathering. I will work on constitutional amendments to strengthen democracy and federalism. Constituency development will be people-centered and transparent.",
                    R.drawable.candidate_nat_5_enyinnaya_abaribe,
                    R.drawable.ypp_flag
                )
                17 -> Sextuple(
                    "Ali Ndume",
                    "All Progressives Congress (APC)",
                    "Senator and former Leader of the Senate. Focused on education and northern development.",
                    "Manifesto: I will sponsor bills that address educational disparities, especially in northern Nigeria. Economic legislation will focus on poverty reduction and youth employment. Security bills will address insurgency and banditry through comprehensive approaches. Infrastructure development will be prioritized through legislative support. I will work on agricultural reforms to boost food security and farmers' welfare. Healthcare legislation will focus on primary healthcare and disease prevention. Constituency projects will be transparent and development-focused.",
                    R.drawable.candidate_nat_6_ali_ndume,
                    R.drawable.apc_flag
                )
                18 -> Sextuple(
                    "Biodun Olujimi",
                    "Peoples Democratic Party (PDP)",
                    "Senator and former Deputy Governor of Ekiti State. Advocate for women empowerment and gender equality.",
                    "Manifesto: I will champion legislation that promotes gender equality, women empowerment, and social inclusion. Economic bills will support women entrepreneurs and small businesses. Education reforms will focus on girl-child education and STEM programs for women. Healthcare legislation will address maternal and child health issues. Security bills will consider gender perspectives and protection of vulnerable groups. I will work on constitutional amendments to promote women's rights and participation in governance. Constituency development will prioritize women and youth programs.",
                    R.drawable.candidate_nat_7_biodun_olujimi,
                    R.drawable.pdp_flag
                )
                19 -> Sextuple(
                    "Uche Ekwunife",
                    "All Progressives Grand Alliance (APGA)",
                    "Senator and businesswoman. Focused on economic development and infrastructure.",
                    "Manifesto: I will sponsor bills that promote economic development, infrastructure growth, and job creation. Legislative oversight will ensure quality implementation of government projects. Education reforms will focus on technical and vocational education. Healthcare legislation will improve primary healthcare delivery. Security bills will support community policing and modern security equipment. I will work on agricultural reforms to boost productivity and farmers' income. Constituency development will be transparent and needs-based.",
                    R.drawable.candidate_nat_8_uche_ekwunife,
                    R.drawable.apga_flag
                )
                20 -> Sextuple(
                    "Rochas Okorocha",
                    "Action Alliance (AA)",
                    "Former Governor of Imo State and Senator. Businessman and education philanthropist.",
                    "Manifesto: I will focus on legislation that promotes education, youth empowerment, and economic development. Education bills will support free education and scholarship programs. Economic legislation will promote entrepreneurship and job creation. Security bills will address national security challenges comprehensively. Infrastructure development will be prioritized through legislative support. I will work on constitutional reforms to strengthen democracy. Constituency development will focus on education, healthcare, and infrastructure projects.",
                    R.drawable.candidate_nat_9_rochas_okorocha,
                    R.drawable.aa_flag
                )
                21 -> Sextuple(
                    "Gbenga Daniel",
                    "African Democratic Congress (ADC)",
                    "Former Governor of Ogun State and Senator. Engineer and business development expert.",
                    "Manifesto: I will sponsor bills that promote industrial development, infrastructure growth, and economic diversification. Legislative oversight will ensure efficient project implementation. Education reforms will focus on technical education and skills development. Healthcare legislation will improve healthcare delivery systems. Security bills will support modern security architecture. I will work on agricultural reforms to enhance food security. Constituency development will be transparent and development-focused.",
                    R.drawable.candidate_nat_10_gbenga_daniel,
                    R.drawable.adc_flag
                )
                22 -> Sextuple(
                    "Ben Murray-Bruce",
                    "Social Democratic Party (SDP)",
                    "Senator and business mogul. Founder of Silverbird Group and advocate for common sense governance.",
                    "Manifesto: I will focus on legislation that promotes common sense solutions to national problems. Economic bills will support small businesses and entrepreneurship. Education reforms will ensure quality and access for all Nigerians. Healthcare legislation will focus on affordable healthcare delivery. Security bills will promote intelligence-based security approaches. I will work on transparency and accountability in governance. Constituency development will be people-centered and result-oriented.",
                    R.drawable.candidate_nat_11_ben_murray_bruce,
                    R.drawable.sdp_flag
                )
                else -> Sextuple("Unknown", "Unknown", "No information available", "No manifesto available", R.drawable.placeholder_candidate, R.drawable.placeholder_flag)
            }
            "governorship" -> when (candidateId) {
                23 -> Sextuple(
                    "Babajide Sanwo-Olu",
                    "All Progressives Congress (APC)",
                    "Governor of Lagos State. Focused on infrastructure development and smart city initiatives.",
                    "Manifesto: We will deliver a safer, smarter, and more inclusive state through reliable public transport, efficient waste management, and clean energy solutions. Housing delivery will accelerate with mixed-income schemes and support for local construction firms. Health services will expand with primary care networks, emergency response improvements, and telehealth. Education will be upgraded—teacher development, digitized classrooms, and strong technical colleges linked to industry. We will back startups and creative industries with financing and market access. Citizens will track progress via open dashboards and service charters for every agency.",
                    R.drawable.candidate_gov_1_sanwoolu,
                    R.drawable.apc_flag
                )
                24 -> Sextuple(
                    "Charles Soludo",
                    "All Progressives Grand Alliance (APGA)",
                    "Governor of Anambra State. Former CBN Governor and economic expert.",
                    "Manifesto: Our agenda is a liveable, prosperous state powered by industrial clusters, export zones, and knowledge parks. We will strengthen security, modernize markets, and support MSMEs with finance and training. Health insurance and upgraded hospitals will protect families, while primary schools gain better teachers and learning tools. Roads and bridges will link farms to markets, reducing post-harvest losses and boosting incomes. We will digitize government services to reduce queues and corruption. Environmental stewardship—erosion control, tree planting, and clean waterways—will safeguard communities.",
                    R.drawable.candidate_gov_2_soludo,
                    R.drawable.apga_flag
                )
                25 -> Sextuple(
                    "Nyesom Wike",
                    "Peoples Democratic Party (PDP)",
                    "Governor of Rivers State. Known for massive infrastructure projects and development.",
                    "Manifesto: We will consolidate infrastructure gains with quality roads, bridges, schools, and hospitals that serve every LGA. Jobs will flow from construction, logistics, and industrial parks, with quotas for local hiring. Security partnerships with communities and agencies will keep streets and waterways safe. We will invest in education, sports, and culture to harness the talents of our youth. Healthcare funding will prioritize maternal and child health and emergency services. Governance will be fiscally responsible, transparent, and responsive to citizens' feedback.",
                    R.drawable.candidate_gov_3_wike,
                    R.drawable.pdp_flag
                )
                26 -> Sextuple(
                    "Dapo Abiodun",
                    "All Progressives Congress (APC)",
                    "Governor of Ogun State. Businessman and politician focused on industrial development.",
                    "Manifesto: We will transform Ogun State into an industrial hub through infrastructure development, investment promotion, and business-friendly policies. Education will be revitalized with modern facilities and teacher training. Healthcare will be accessible through primary health centers and health insurance. Agriculture will be modernized to ensure food security and export opportunities. Security will be strengthened through community policing and technology. Youth empowerment will focus on skills development and entrepreneurship. Governance will be transparent and accountable.",
                    R.drawable.candidate_gov_4_dapo_abiodun,
                    R.drawable.apc_flag
                )
                27 -> Sextuple(
                    "Alex Otti",
                    "Labour Party (LP)",
                    "Banker, economist, and Governor of Abia State. Former Group Managing Director of Diamond Bank.",
                    "Manifesto: I will revitalize the economy through private sector growth, investment attraction, and infrastructure development. Education will be prioritized with quality facilities and teacher welfare. Healthcare will be accessible through modern facilities and health insurance. Security will be enhanced through community engagement and technology. Agriculture will be commercialized to create wealth and jobs. Youth empowerment will focus on digital skills and entrepreneurship. Governance will be based on transparency, accountability, and results.",
                    R.drawable.candidate_gov_5_alex_otti,
                    R.drawable.lp_flag
                )
                28 -> Sextuple(
                    "Uba Sani",
                    "All Progressives Congress (APC)",
                    "Governor of Kaduna State. Former banker and political economist focused on security and development.",
                    "Manifesto: We will prioritize security through community engagement, technology, and inter-agency cooperation. Education will be transformed with quality infrastructure and teacher development. Healthcare will be accessible through primary health centers and health insurance. Agriculture will be modernized to ensure food security and economic growth. Infrastructure development will focus on roads, water, and electricity. Youth empowerment will create opportunities through skills training and entrepreneurship. Governance will be inclusive and transparent.",
                    R.drawable.candidate_gov_6_uba_sani,
                    R.drawable.apc_flag
                )
                29 -> Sextuple(
                    "Peter Mbah",
                    "Peoples Democratic Party (PDP)",
                    "Governor of Enugu State. Businessman and lawyer focused on economic transformation.",
                    "Manifesto: I will transform Enugu State into a economic hub through infrastructure development, investment promotion, and private sector growth. Education will be revitalized with modern facilities and digital learning. Healthcare will be accessible through primary health centers and health insurance. Security will be strengthened through community policing and technology. Agriculture will be commercialized to create wealth and jobs. Youth empowerment will focus on digital skills and entrepreneurship. Governance will be transparent and result-oriented.",
                    R.drawable.candidate_gov_7_peter_mbah,
                    R.drawable.pdp_flag
                )
                30 -> Sextuple(
                    "Hyacinth Alia",
                    "All Progressives Congress (APC)",
                    "Governor of Benue State. Catholic priest and advocate for agricultural development.",
                    "Manifesto: We will revolutionize agriculture through mechanization, processing, and export opportunities. Education will be prioritized with quality infrastructure and teacher welfare. Healthcare will be accessible through primary health centers and health insurance. Security will be enhanced through community engagement and technology. Infrastructure development will focus on roads, water, and electricity. Youth empowerment will create opportunities through agricultural value chains. Governance will be inclusive and transparent.",
                    R.drawable.candidate_gov_8_hyacinth_alia,
                    R.drawable.apc_flag
                )
                31 -> Sextuple(
                    "Umo Eno",
                    "Peoples Democratic Party (PDP)",
                    "Governor of Akwa Ibom State. Businessman and hospitality expert focused on tourism development.",
                    "Manifesto: I will develop Akwa Ibom as a tourism destination through infrastructure development, investment promotion, and cultural preservation. Education will be revitalized with quality facilities and teacher training. Healthcare will be accessible through modern facilities and health insurance. Security will be strengthened through community policing and technology. Agriculture will be commercialized to ensure food security. Youth empowerment will focus on hospitality skills and entrepreneurship. Governance will be transparent and accountable.",
                    R.drawable.candidate_gov_9_umo_eno,
                    R.drawable.pdp_flag
                )
                32 -> Sextuple(
                    "Babagana Zulum",
                    "All Progressives Congress (APC)",
                    "Governor of Borno State. Professor and expert in agriculture and rural development.",
                    "Manifesto: We will continue the reconstruction and development of Borno State post-insurgency. Education will be prioritized with safe schools and quality teaching. Healthcare will be accessible through rebuilt facilities and health insurance. Security will remain paramount with community engagement and technology. Agriculture will be revitalized to ensure food security and economic recovery. Infrastructure development will focus on rebuilding communities. Youth empowerment will create opportunities through skills training and entrepreneurship.",
                    R.drawable.candidate_gov_10_babagana_zulum,
                    R.drawable.apc_flag
                )
                33 -> Sextuple(
                    "Seyi Makinde",
                    "Peoples Democratic Party (PDP)",
                    "Governor of Oyo State. Engineer and businessman focused on infrastructure and education.",
                    "Manifesto: We will continue the infrastructure revolution with focus on roads, water, and electricity projects. Education will be free and qualitative with modern facilities and teacher welfare. Healthcare will be accessible through primary health centers and health insurance scheme. Agriculture will be modernized through mechanization and value addition. Security will be enhanced through community policing and technology. Youth empowerment will create opportunities through skills acquisition and entrepreneurship. Governance will be transparent, accountable, and people-centered.",
                    R.drawable.candidate_gov_11_seyi_makinde,
                    R.drawable.pdp_flag
                )
                else -> Sextuple("Unknown", "Unknown", "No information available", "No manifesto available", R.drawable.placeholder_candidate, R.drawable.placeholder_flag)
            }
            else -> Sextuple("Unknown", "Unknown", "No information available", "No manifesto available", R.drawable.placeholder_candidate, R.drawable.placeholder_flag)
        }
    }

    private fun showLoading(show: Boolean) {
        if (show) {
            progressBar.visibility = View.VISIBLE
            contentLayout.visibility = View.GONE
        } else {
            progressBar.visibility = View.GONE
            contentLayout.visibility = View.VISIBLE
        }
    }

    private fun showVoteLoading(isLoading: Boolean) {
        btnVote.isEnabled = !isLoading
        btnVote.text = if (isLoading) "Processing Vote..." else "VOTE FOR THIS CANDIDATE"
    }

    private fun showVoteConfirmation(candidateId: Int, electionType: String, userVin: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                withTimeout(8000) {
                    val (candidateName, candidateParty) = FirebaseHelper.getCandidateInfo(electionType, candidateId)

                    val vote = Vote(
                        id = "${userVin}_$electionType",
                        userId = userVin,
                        electionType = electionType,
                        candidateId = candidateId,
                        candidateName = candidateName,
                        candidateParty = candidateParty
                    )

                    val success = FirebaseHelper.saveVote(vote)

                    runOnUiThread {
                        if (success) {
                            Toast.makeText(this@CandidateProfileActivity, "✓ Vote recorded!", Toast.LENGTH_SHORT).show()

                            val intent = Intent(this@CandidateProfileActivity, ResultsActivity::class.java).apply {
                                putExtra("electionType", electionType)
                                putExtra("userVin", userVin)
                            }
                            startActivity(intent)
                            finish()
                        } else {
                            showVoteLoading(false)
                            Toast.makeText(this@CandidateProfileActivity, "Vote failed. Please try again.", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            } catch (e: TimeoutCancellationException) {
                runOnUiThread {
                    showVoteLoading(false)
                    Toast.makeText(this@CandidateProfileActivity, "Vote timeout. Please try again.", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                runOnUiThread {
                    showVoteLoading(false)
                    Toast.makeText(this@CandidateProfileActivity, "Vote failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}

// Six-value tuple for returning candidate info
data class Sextuple<out A, out B, out C, out D, out E, out F>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D,
    val fifth: E,
    val sixth: F
)