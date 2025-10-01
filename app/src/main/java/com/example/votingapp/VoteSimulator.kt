import android.content.Context
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import com.example.votingapp.Sextuple
import com.example.votingapp.R
import java.util.Random

class VoteSimulator(private val context: Context) {
    private val handler = Handler(Looper.getMainLooper())
    private var isSimulating = false
    private val random = Random()
    private val parties = arrayOf(
        "APC", "PDP", "LP", "NNPP", "AAC", "ADC", "SDP",
        "ANN", "ANRP", "SNP", "AAP", "YPP", "AA", "APGA"
    )
    private val candidates = arrayOf(
        "Bola Ahmed Tinubu", "Atiku Abubakar", "Peter Obi", "Rabiu Kwankwaso",
        "Omoyele Sowore", "Kingsley Moghalu", "Yele Sowore", "Fela Durotoye",
        "Tope Fasua", "Ahmed Buhari", "Chike Ukaegbu", "Ahmed Lawan",
        "Bukola Saraki", "Ike Ekweremadu", "Ovie Omo-Agege", "Enyinnaya Abaribe",
        "Ali Ndume", "Biodun Olujimi", "Uche Ekwunife", "Rochas Okorocha",
        "Gbenga Daniel", "Ben Murray-Bruce", "Babajide Sanwo-Olu", "Charles Soludo",
        "Nyesom Wike", "Dapo Abiodun", "Alex Otti", "Uba Sani", "Peter Mbah",
        "Hyacinth Alia", "Umo Eno", "Babagana Zulum", "Seyi Makinde"
    )

    fun startSimulation() {
        if (isSimulating) return

        isSimulating = true
        Toast.makeText(context, "Vote simulation started (1 vote/min)", Toast.LENGTH_SHORT).show()

        // Schedule the first vote
        handler.postDelayed(voteRunnable, 60000) // 60 seconds = 1 minute
    }

    fun stopSimulation() {
        isSimulating = false
        handler.removeCallbacks(voteRunnable)
        Toast.makeText(context, "Vote simulation stopped", Toast.LENGTH_SHORT).show()
    }

    private val voteRunnable = object : Runnable {
        override fun run() {
            if (isSimulating) {
                // Simulate a random vote
                simulateRandomVote()

                // Schedule the next vote
                handler.postDelayed(this, 60000) // 60 seconds = 1 minute
            }
        }
    }

    private fun simulateRandomVote() {
        val candidateIndex = random.nextInt(candidates.size)
        val partyIndex = random.nextInt(parties.size)

        val candidateName = candidates[candidateIndex]
        val partyName = parties[partyIndex]

        // In a real app, you would save this to your database
        // For simulation, we'll just show a toast
        Toast.makeText(
            context,
            "Simulated vote for: $candidateName ($partyName)",
            Toast.LENGTH_SHORT
        ).show()

        // You could also update a live data object if you're using MVVM
        // or send a broadcast to update UI components
    }

    fun isSimulating(): Boolean {
        return isSimulating
    }

    fun cleanup() {
        stopSimulation()
    }
}