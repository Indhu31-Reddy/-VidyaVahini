package com.example.vidyavahini.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.vidyavahini.adapters.RouteAdapter
import com.example.vidyavahini.databinding.ActivityRouteSelectionBinding
import com.example.vidyavahini.models.Route
import com.example.vidyavahini.utils.FirebaseHelper
import com.example.vidyavahini.utils.SharedPrefsHelper

class RouteSelectionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRouteSelectionBinding
    private val routes = mutableListOf<Route>()
    private lateinit var adapter: RouteAdapter

    // Hardcoded fallback routes in case Firebase is not configured yet
    private val fallbackRoutes = listOf(
        Route(
            routeId = "route_001",
            name = "Dharwad → SDM College",
            stops = listOf("Kalaghatagi", "Bridge", "Market Square", "Circle", "SDM Gate"),
            avgTimeBetweenStopsMin = 7
        ),
        Route(
            routeId = "route_002",
            name = "Hubli Junction → University",
            stops = listOf("Railway Station", "KCD Circle", "Gandhi Nagar", "Campus Gate"),
            avgTimeBetweenStopsMin = 8
        ),
        Route(
            routeId = "route_003",
            name = "Navalgund → Dharwad City",
            stops = listOf("Navalgund Depot", "Byahatti", "Jubilee Circle", "Dharwad City"),
            avgTimeBetweenStopsMin = 10
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRouteSelectionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = RouteAdapter(routes) { route ->
            SharedPrefsHelper.saveSelectedRoute(this, route.routeId, route.name)
            startActivity(Intent(this, DashboardActivity::class.java))
            finish()
        }

        binding.rvRoutes.layoutManager = LinearLayoutManager(this)
        binding.rvRoutes.adapter = adapter

        loadRoutes()
    }

    private fun loadRoutes() {
        binding.progressBar.visibility = View.VISIBLE
        FirebaseHelper.getRoutes(
            onSuccess = { fetched ->
                binding.progressBar.visibility = View.GONE
                routes.clear()
                if (fetched.isEmpty()) {
                    routes.addAll(fallbackRoutes)
                } else {
                    routes.addAll(fetched)
                }
                adapter.notifyDataSetChanged()
            },
            onError = {
                binding.progressBar.visibility = View.GONE
                // Use fallback routes if Firebase fails
                routes.clear()
                routes.addAll(fallbackRoutes)
                adapter.notifyDataSetChanged()
                Toast.makeText(this, "Using offline data", Toast.LENGTH_SHORT).show()
            }
        )
    }
}
