// CandidatesAdapter.kt
package com.example.votingapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class CandidatesAdapter(
    private val candidates: List<Candidate>,
    private val onCandidateClicked: (Candidate) -> Unit
) : RecyclerView.Adapter<CandidatesAdapter.CandidateViewHolder>() {

    class CandidateViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivCandidatePhoto: ImageView = itemView.findViewById(R.id.ivCandidatePhoto)
        val tvCandidateName: TextView = itemView.findViewById(R.id.tvCandidateName)
        val tvCandidateParty: TextView = itemView.findViewById(R.id.tvCandidateParty)
        val ivPartyFlag: ImageView = itemView.findViewById(R.id.ivPartyFlag)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CandidateViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_candidate, parent, false) // Make sure this matches your layout file name
        return CandidateViewHolder(view)
    }

    override fun onBindViewHolder(holder: CandidateViewHolder, position: Int) {
        val candidate = candidates[position]

        holder.ivCandidatePhoto.setImageResource(candidate.photoResId)
        holder.tvCandidateName.text = candidate.name
        holder.tvCandidateParty.text = candidate.party
        holder.ivPartyFlag.setImageResource(candidate.partyFlagResId)

        holder.itemView.setOnClickListener {
            onCandidateClicked(candidate)
        }
    }

    override fun getItemCount(): Int = candidates.size
}