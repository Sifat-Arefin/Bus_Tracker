package com.example.tracker.data.model

data class User(
    val uid: String = "",
    val name: String = "",
    val phone: String = "",
    val email: String = "",
    val address: String = "",
    val role: String = "student" // "student" or "driver"
)
