package com.example.tracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.tracker.ui.screens.DriverScreen
import com.example.tracker.ui.screens.HomeScreen
import com.example.tracker.ui.screens.ScheduleScreen
import com.example.tracker.ui.screens.UserMapScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Enable edge-to-edge to allow the app to use the full screen and handle insets manually
        enableEdgeToEdge()
        
        setContent {
            BusTrackerApp()
        }
    }
}

@Composable
fun BusTrackerApp() {
    var currentScreen by remember { mutableStateOf("home") }

    // Handle system back button to go back to HomeScreen instead of closing the app
    BackHandler(enabled = currentScreen != "home") {
        currentScreen = "home"
    }

    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFFFFFAED)
        ) {
            when (currentScreen) {
                "home" -> HomeScreen(
                    onDriverClick   = { currentScreen = "driver"   },
                    onUserClick     = { currentScreen = "user"     },
                    onScheduleClick = { currentScreen = "schedule" }
                )
                "driver" -> DriverScreen(
                    onBack = { currentScreen = "home" }
                )
                "user" -> UserMapScreen(
                    onBack = { currentScreen = "home" }
                )
                "schedule" -> ScheduleScreen(
                    onBack = { currentScreen = "home" }
                )
            }
        }
    }
}
