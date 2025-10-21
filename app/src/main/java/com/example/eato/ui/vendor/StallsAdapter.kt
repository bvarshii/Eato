package com.example.eato.ui.vendor

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.eato.repo.DataRepository

class StallsAdapter(
    private val stalls: List<DataRepository.Stall>,
    private val onStallClick: (DataRepository.Stall) -> Unit
) : RecyclerView.Adapter<StallsAdapter.StallViewHolder>() {

    class StallViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val nameTextView: TextView = view.findViewById(android.R.id.text1)
        val descTextView: TextView = view.findViewById(android.R.id.text2)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StallViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(android.R.layout.simple_list_item_2, parent, false)
        return StallViewHolder(view)
    }

    override fun onBindViewHolder(holder: StallViewHolder, position: Int) {
        val stall = stalls[position]
        holder.nameTextView.text = stall.name
        holder.descTextView.text = stall.desc
        
        holder.itemView.setOnClickListener {
            onStallClick(stall)
        }
    }

    override fun getItemCount() = stalls.size
}
