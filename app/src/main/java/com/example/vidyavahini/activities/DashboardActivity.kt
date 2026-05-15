package com.example.vidyavahini.activities

import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.vidyavahini.R
import com.example.vidyavahini.adapters.PingFeedAdapter
import com.example.vidyavahini.databinding.ActivityDashboardBinding
import com.example.vidyavahini.models.Ping
import com.example.vidyavahini.models.Route
import com.example.vidyavahini.utils.ETACalculator
import com.example.vidyavahini.utils.FirebaseHelper
import com.example.vidyavahini.utils.SharedPrefsHelper
import com.google.firebase.database.ValueEventListener

class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding
    private lateinit var pingAdapter: PingFeedAdapter
    private var pingsListener: ValueEventListener? = null
    private var breakdownListener: ValueEventListener? = null
    private var routeId: String = ""
    private var currentRoute: Route? = null
    private var latestPing: Ping? = null

    // Demo stops for route line visualization
    private val demoStops = listOf("Kalaghatagi", "Bridge", "Market Square", "Circle", "SDM Gate")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        routeId = SharedPrefsHelper.getSelectedRouteId(this) ?: ""
        val routeName = SharedPrefsHelper.getSelectedRouteName(this)

        // Setup toolbar
        binding.tvRouteName.text = routeName
        binding.btnSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        // Setup RecyclerView for ping feed
        pingAdapter = PingFeedAdapter()
        binding.rvPingFeed.layoutManager = LinearLayoutManager(this)
        binding.rvPingFeed.adapter = pingAdapter

        // Button: PING BUS
        binding.btnPingBus.setOnClickListener {
            showPingDialog()
        }

        // Button: REPORT breakdown
        binding.btnReport.setOnClickListener {
            showBreakdownDialog()
        }

        // Button: REACHED safely
        binding.btnReached.setOnClickListener {
            sendSafeReachSMS()
        }

        // Nav bottom
        binding.navDashboard.setOnClickListener { /* already here */ }
        binding.navRoutes.setOnClickListener {
            startActivity(Intent(this, RouteSelectionActivity::class.java))
        }
        binding.navSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        startListening()
    }

    private fun startListening() {
        if (routeId.isEmpty()) return

        // Listen to pings
        pingsListener = FirebaseHelper.listenToPings(routeId) { pings ->
            pingAdapter.updatePings(pings)
            latestPing = pings.firstOrNull()
            updateETA()
            updateRouteLine(latestPing)
            // Update last update time
            latestPing?.let {
                binding.tvLastUpdate.text = "Last update: ${ETACalculator.formatTimestamp(it.timestamp)}"
            }
        }

        // Listen to breakdowns
        breakdownListener = FirebaseHelper.listenToBreakdown(routeId) { breakdown ->
            if (breakdown.active) {
                binding.breakdownBanner.visibility = View.VISIBLE
            } else {
                binding.breakdownBanner.visibility = View.GONE
            }
        }
    }

    private fun updateETA() {
        val route = currentRoute
        if (route == null) {
            // Use demo data
            val ping = latestPing
            if (ping != null) {
                val stopIndex = demoStops.indexOfFirst {
                    it.equals(ping.landmark, ignoreCase = true)
                }
                val destIndex = demoStops.size - 1
                if (stopIndex != -1 && stopIndex < destIndex) {
                    val eta = (destIndex - stopIndex) * 7
                    binding.tvEtaMinutes.text = eta.toString()
                } else {
                    binding.tvEtaMinutes.text = "?"
                }
            }
            return
        }
        val userStop = SharedPrefsHelper.getUserStop(this).ifEmpty { route.stops.lastOrNull() ?: "" }
        val eta = ETACalculator.calculate(route, latestPing, userStop)
        binding.tvEtaMinutes.text = if (eta >= 0) eta.toString() else "--"
    }

    private fun updateRouteLine(ping: Ping?) {
        if (ping != null) {
            binding.tvBusCurrentStop.text = "Bus at: ${ping.landmark}"
        } else {
            binding.tvBusCurrentStop.text = "Waiting for ping..."
        }
    }

    private fun showPingDialog() {
        val stops = currentRoute?.stops ?: demoStops
        val stopsArray = stops.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("🚌 Where did you see the bus?")
            .setItems(stopsArray) { _, which ->
                val landmark = stops[which]
                FirebaseHelper.sendPing(routeId, landmark)
                Toast.makeText(this, "Ping sent: Bus at $landmark", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showBreakdownDialog() {
        AlertDialog.Builder(this)
            .setTitle("⚠️ Report Breakdown")
            .setMessage("Report bus breakdown to all students on this route?")
            .setPositiveButton("Yes, Report") { _, _ ->
                FirebaseHelper.reportBreakdown(routeId, true)
                Toast.makeText(this, "Breakdown reported!", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Clear Alert") { _, _ ->
                FirebaseHelper.reportBreakdown(routeId, false)
                Toast.makeText(this, "Alert cleared", Toast.LENGTH_SHORT).show()
            }
            .setNeutralButton("Cancel", null)
            .show()
    }

    private fun sendSafeReachSMS() {
        val parentNumber = SharedPrefsHelper.getParentContact(this)
        if (parentNumber.isEmpty()) {
            Toast.makeText(this, "Please add parent contact in Settings", Toast.LENGTH_LONG).show()
            startActivity(Intent(this, SettingsActivity::class.java))
            return
        }
        val routeName = SharedPrefsHelper.getSelectedRouteName(this)
        val message = "✅ I have reached safely! Route: $routeName. - Sent via Vidya-Vahini"
        val smsIntent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("smsto:$parentNumber")
            putExtra("sms_body", message)
        }
        try {
            startActivity(smsIntent)
        } catch (e: Exception) {
            Toast.makeText(this, "SMS app not available", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        pingsListener?.let { FirebaseHelper.removePingsListener(routeId, it) }
        breakdownListener?.let { FirebaseHelper.removeBreakdownListener(routeId, it) }
    }
}
