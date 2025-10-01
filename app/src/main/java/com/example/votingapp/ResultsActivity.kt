package com.example.votingapp

import android.graphics.Color
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.ValueFormatter
import com.google.firebase.firestore.FirebaseFirestore

class ResultsActivity : AppCompatActivity() {

    private lateinit var barChart: BarChart
    private lateinit var tvTitle: TextView
    private lateinit var tvLoading: TextView
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_results)

        val electionType = intent.getStringExtra("electionType") ?: ""
        val userVin = intent.getStringExtra("userVin") ?: ""
        val fromSimulation = intent.getBooleanExtra("fromSimulation", false)

        barChart = findViewById(R.id.barChart)
        tvTitle = findViewById(R.id.tvResultsTitle)
        tvLoading = findViewById(R.id.tvLoading)

        tvTitle.text = "${electionType.replaceFirstChar { it.uppercase() }} Election Results"

        if (fromSimulation) {
            tvLoading.text = "Loading simulation results..."
        } else {
            tvLoading.text = "Loading live results..."
            Toast.makeText(this, "Thank you for voting!", Toast.LENGTH_SHORT).show()
        }

        setupChartConfiguration()
        listenForResults(electionType)
    }

    private fun setupChartConfiguration() {
        barChart.setNoDataText("Loading results...")
        barChart.setNoDataTextColor(Color.GRAY)
        barChart.description.isEnabled = false
        barChart.legend.isEnabled = true
        barChart.setFitBars(true)

        // X-axis setup
        val xAxis = barChart.xAxis
        xAxis.position = XAxis.XAxisPosition.BOTTOM
        xAxis.granularity = 1f
        xAxis.setDrawGridLines(false)
        xAxis.textSize = 9f
        xAxis.labelRotationAngle = -45f

        // Y-axis setup
        barChart.axisLeft.setDrawGridLines(false)
        barChart.axisRight.isEnabled = false

        // Performance optimizations
        barChart.setDrawBarShadow(false)
        barChart.setDrawValueAboveBar(true)
        barChart.isHighlightPerTapEnabled = false
        barChart.isHighlightPerDragEnabled = false
    }

    private fun listenForResults(electionType: String) {
        db.collection("votes")
            .whereEqualTo("electionType", electionType)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    tvLoading.text = "Error loading results"
                    return@addSnapshotListener
                }

                if (snapshot != null && !snapshot.isEmpty) {
                    val results = snapshot.documents
                        .groupBy { it.getString("candidateName") ?: "Unknown" }
                        .map { (name, docs) -> name to docs.size }
                        .sortedByDescending { it.second } // ✅ highest votes first

                    tvLoading.visibility = TextView.GONE
                    showResults(results)
                } else {
                    tvLoading.text = "No votes yet. Be the first!"
                }
            }
    }

    private fun showResults(results: List<Pair<String, Int>>) {
        val entries = ArrayList<BarEntry>()
        val labels = ArrayList<String>()

        // ✅ Extended color palette (33 distinct colors)
        val baseColors = listOf(
            Color.RED, Color.BLUE, Color.GREEN, Color.MAGENTA, Color.CYAN,
            Color.YELLOW, Color.DKGRAY, Color.LTGRAY, Color.parseColor("#FF9800"),
            Color.parseColor("#9C27B0"), Color.parseColor("#009688"),
            Color.parseColor("#3F51B5"), Color.parseColor("#795548"),
            Color.parseColor("#607D8B"), Color.parseColor("#E91E63"),
            Color.parseColor("#673AB7"), Color.parseColor("#4CAF50"),
            Color.parseColor("#FFC107"), Color.parseColor("#00BCD4"),
            Color.parseColor("#8BC34A"), Color.parseColor("#CDDC39"),
            Color.parseColor("#F44336"), Color.parseColor("#9E9E9E"),
            Color.parseColor("#2196F3"), Color.parseColor("#FF5722"),
            Color.parseColor("#FFEB3B"), Color.parseColor("#76FF03"),
            Color.parseColor("#00E5FF"), Color.parseColor("#FF4081"),
            Color.parseColor("#FF6D00"), Color.parseColor("#651FFF"),
            Color.parseColor("#AEEA00"), Color.parseColor("#D50000")
        )

        results.forEachIndexed { index, (candidate, votes) ->
            entries.add(BarEntry(index.toFloat(), votes.toFloat()))
            labels.add(candidate) // ✅ just candidate name on X-axis
        }

        val dataSet = BarDataSet(entries, "Vote Count").apply {
            colors = List(entries.size) { baseColors[it % baseColors.size] }
            valueTextColor = Color.BLACK
            valueTextSize = 12f // shows vote counts above bars
        }

        val barData = BarData(dataSet).apply {
            barWidth = 0.4f
            // ✅ FIXED: Added proper ValueFormatter with explicit parameter types
            setValueFormatter(object : ValueFormatter() {
                override fun getFormattedValue(value: Float): String {
                    return if (value > 0) value.toInt().toString() else ""
                }
            })
        }

        if (barChart.data != null && barChart.data.dataSetCount > 0) {
            val existingDataSet = barChart.data.getDataSetByIndex(0) as BarDataSet
            existingDataSet.values = entries
            existingDataSet.colors = dataSet.colors
            barChart.data.notifyDataChanged()
            barChart.notifyDataSetChanged()
        } else {
            barChart.data = barData
        }

        // X-axis setup with labels
        val xAxis = barChart.xAxis
        xAxis.valueFormatter = IndexAxisValueFormatter(labels)
        xAxis.labelCount = labels.size

        barChart.invalidate()
    }
}