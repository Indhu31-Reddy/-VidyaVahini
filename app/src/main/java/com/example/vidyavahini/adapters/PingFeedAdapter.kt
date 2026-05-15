package com.example.vidyavahini.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.vidyavahini.R
import com.example.vidyavahini.models.Ping
import com.example.vidyavahini.utils.ETACalculator

class PingFeedAdapter(
    private val pings: MutableList<Ping> = mutableListOf()
) : RecyclerView.Adapter<PingFeedAdapter.PingViewHolder>() {

    inner class PingViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvLandmark: TextView = view.findViewById(R.id.tvPingLandmark)
        val tvTime: TextView = view.findViewById(R.id.tvPingTime)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PingViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_ping, parent, false)
        return PingViewHolder(view)
    }

    override fun onBindViewHolder(holder: PingViewHolder, position: Int) {
        val ping = pings[position]
        holder.tvLandmark.text = "🚌 Bus at ${ping.landmark}"
        holder.tvTime.text = ETACalculator.formatTimestamp(ping.timestamp)
    }

    override fun getItemCount() = pings.size

    fun updatePings(newPings: List<Ping>) {
        pings.clear()
        pings.addAll(newPings)
        notifyDataSetChanged()
    }
}
