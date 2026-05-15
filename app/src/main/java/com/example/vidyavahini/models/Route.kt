package com.example.vidyavahini.models

data class Route(
    val routeId: String = "",
    val name: String = "",
    val stops: List<String> = emptyList(),
    val avgTimeBetweenStopsMin: Int = 7,
    val pings: Map<String, Ping> = emptyMap()
)
