package com.example.tracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.tracker.ui.screens.DriverScreen
import com.example.tracker.ui.screens.HomeScreen
import com.example.tracker.ui.screens.UserMapScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BusTrackerApp()
        }
    }
}

@Composable
fun BusTrackerApp() {
    var currentScreen by remember { mutableStateOf("home") }

    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            when (currentScreen) {
                "home" -> HomeScreen(
                    onDriverClick = { currentScreen = "driver" },
                    onUserClick = { currentScreen = "user" }
                )
                "driver" -> DriverScreen(
                    onBack = { currentScreen = "home" }
                )
                "user" -> UserMapScreen(
                    onBack = { currentScreen = "home" }
                )
            }
        }
    }
}
