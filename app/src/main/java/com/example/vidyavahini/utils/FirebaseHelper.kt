package com.example.vidyavahini.utils

import com.example.vidyavahini.models.Breakdown
import com.example.vidyavahini.models.Ping
import com.example.vidyavahini.models.Route
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ServerValue
import com.google.firebase.database.ValueEventListener

object FirebaseHelper {

    private val db = FirebaseDatabase.getInstance().reference

    fun getRoutes(onSuccess: (List<Route>) -> Unit, onError: (String) -> Unit) {
        db.child("routes").addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val routes = mutableListOf<Route>()
                for (child in snapshot.children) {
                    val routeId = child.key ?: continue
                    val name = child.child("name").getValue(String::class.java) ?: ""
                    val avgTime = child.child("avgTimeBetweenStopsMin").getValue(Int::class.java) ?: 7
                    val stops = mutableListOf<String>()
                    child.child("stops").children.forEach { stops.add(it.getValue(String::class.java) ?: "") }
                    routes.add(Route(routeId = routeId, name = name, stops = stops, avgTimeBetweenStopsMin = avgTime))
                }
                onSuccess(routes)
            }

            override fun onCancelled(error: DatabaseError) {
                onError(error.message)
            }
        })
    }

    fun listenToPings(
        routeId: String,
        onUpdate: (List<Ping>) -> Unit
    ): ValueEventListener {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val pings = mutableListOf<Ping>()
                for (child in snapshot.children) {
                    val landmark = child.child("landmark").getValue(String::class.java) ?: ""
                    val timestamp = child.child("timestamp").getValue(Long::class.java) ?: 0L
                    val userId = child.child("userId").getValue(String::class.java) ?: ""
                    pings.add(Ping(landmark = landmark, timestamp = timestamp, userId = userId))
                }
                // Sort newest first
                pings.sortByDescending { it.timestamp }
                onUpdate(pings)
            }

            override fun onCancelled(error: DatabaseError) {}
        }
        db.child("routes/$routeId/pings")
            .orderByChild("timestamp")
            .limitToLast(10)
            .addValueEventListener(listener)
        return listener
    }

    fun removePingsListener(routeId: String, listener: ValueEventListener) {
        db.child("routes/$routeId/pings").removeEventListener(listener)
    }

    fun sendPing(routeId: String, landmark: String) {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: "anon"
        val pingData = mapOf(
            "landmark" to landmark,
            "timestamp" to ServerValue.TIMESTAMP,
            "userId" to userId
        )
        db.child("routes/$routeId/pings").push().setValue(pingData)
    }

    fun reportBreakdown(routeId: String, active: Boolean) {
        val data = mapOf(
            "active" to active,
            "reportedAt" to if (active) ServerValue.TIMESTAMP else 0
        )
        db.child("breakdowns/$routeId").setValue(data)
    }

    fun listenToBreakdown(
        routeId: String,
        onUpdate: (Breakdown) -> Unit
    ): ValueEventListener {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val active = snapshot.child("active").getValue(Boolean::class.java) ?: false
                val reportedAt = snapshot.child("reportedAt").getValue(Long::class.java) ?: 0L
                onUpdate(Breakdown(active = active, reportedAt = reportedAt))
            }

            override fun onCancelled(error: DatabaseError) {}
        }
        db.child("breakdowns/$routeId").addValueEventListener(listener)
        return listener
    }

    fun removeBreakdownListener(routeId: String, listener: ValueEventListener) {
        db.child("breakdowns/$routeId").removeEventListener(listener)
    }
}
