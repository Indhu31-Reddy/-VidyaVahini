package com.example.vidyavahini.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.vidyavahini.R
import com.example.vidyavahini.models.Route

class RouteAdapter(
    private val routes: List<Route>,
    private val onSelect: (Route) -> Unit
) : RecyclerView.Adapter<RouteAdapter.RouteViewHolder>() {

    inner class RouteViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvRouteName: TextView = view.findViewById(R.id.tvRouteName)
        val tvStops: TextView = view.findViewById(R.id.tvStops)
        val btnSelect: Button = view.findViewById(R.id.btnSelectRoute)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RouteViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_route, parent, false)
        return RouteViewHolder(view)
    }

    override fun onBindViewHolder(holder: RouteViewHolder, position: Int) {
        val route = routes[position]
        holder.tvRouteName.text = route.name
        holder.tvStops.text = route.stops.joinToString(" → ")
        holder.btnSelect.setOnClickListener { onSelect(route) }
    }

    override fun getItemCount() = routes.size
}
