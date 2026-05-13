package com.example.tracker.domain.model

data class BusLocation(
    val id: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val timestamp: Long = 0L,
    val driverName: String = "",
    val driverPhone: String = ""
)
