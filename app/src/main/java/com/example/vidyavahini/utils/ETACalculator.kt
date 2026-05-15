package com.example.vidyavahini.utils

import com.example.vidyavahini.models.Ping
import com.example.vidyavahini.models.Route

object ETACalculator {

    /**
     * Calculates ETA in minutes from the latest ping to a destination stop.
     * Returns -1 if unable to calculate.
     */
    fun calculate(route: Route, latestPing: Ping?, destinationStop: String): Int {
        if (latestPing == null || route.stops.isEmpty()) return -1

        val currentStopIndex = route.stops.indexOfFirst {
            it.equals(latestPing.landmark, ignoreCase = true)
        }
        val destinationIndex = route.stops.indexOfFirst {
            it.equals(destinationStop, ignoreCase = true)
        }

        if (currentStopIndex == -1 || destinationIndex == -1) return -1
        if (currentStopIndex >= destinationIndex) return 0

        val stopsRemaining = destinationIndex - currentStopIndex
        return stopsRemaining * route.avgTimeBetweenStopsMin
    }

    /**
     * Format milliseconds ago as a readable string
     */
    fun formatTimestamp(timestampMillis: Long): String {
        val now = System.currentTimeMillis()
        val diff = now - timestampMillis
        return when {
            diff < 60_000 -> "Just now"
            diff < 3_600_000 -> "${diff / 60_000} mins ago"
            else -> "${diff / 3_600_000} hrs ago"
        }
    }
}
