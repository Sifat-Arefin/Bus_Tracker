package com.example.tracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tracker.ui.screens.DriverScreen
import com.example.tracker.ui.screens.HomeScreen
import com.example.tracker.ui.screens.LoginScreen
import com.example.tracker.ui.screens.SignUpScreen
import com.example.tracker.ui.screens.ScheduleScreen
import com.example.tracker.ui.screens.UserMapScreen
import com.example.tracker.ui.screens.UserProfileScreen
import com.example.tracker.ui.theme.TrackerTheme
import com.example.tracker.ui.viewModel.AuthViewModel
import com.google.firebase.auth.FirebaseAuth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TrackerTheme {
                BusTrackerApp()
            }
        }
    }
}

@Composable
fun BusTrackerApp() {
    val authViewModel: AuthViewModel = viewModel()
    val currentUser = remember { FirebaseAuth.getInstance().currentUser }
    
    // Start at login if not authenticated, otherwise home
    var currentScreen by remember { 
        mutableStateOf(if (currentUser == null) "login" else "home") 
    }

    BackHandler(enabled = currentScreen != "home" && currentScreen != "login") {
        currentScreen = "home"
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFFFFAED)
    ) {
        when (currentScreen) {
            "login" -> LoginScreen(
                onLoginSuccess = { 
                    currentScreen = "home"
                },
                onSignUpClick = { currentScreen = "signup" },
                viewModel = authViewModel
            )
            "signup" -> SignUpScreen(
                onSignUpSuccess = { 
                    currentScreen = "home"
                },
                onLoginClick = { currentScreen = "login" },
                onBack = { 
                    currentScreen = "login"
                },
                viewModel = authViewModel
            )
            "home" -> HomeScreen(
                onDriverClick   = { 
                    currentScreen = "driver"
                },
                onUserClick     = { 
                    currentScreen = "user"
                },
                onScheduleClick = { currentScreen = "schedule" },
                onProfileClick  = {
                    currentScreen = "profile"
                },
                onLogout = {
                    authViewModel.logout()
                    currentScreen = "login"
                },
                authViewModel = authViewModel
            )
            "driver" -> DriverScreen(
                onBack = { currentScreen = "home" },
                onLogout = { 
                    authViewModel.logout()
                    currentScreen = "login"
                },
                authViewModel = authViewModel
            )
            "user" -> UserMapScreen(
                onBack = { currentScreen = "home" },
                onLogout = { 
                    authViewModel.logout()
                    currentScreen = "login"
                },
                authViewModel = authViewModel
            )
            "schedule" -> ScheduleScreen(
                onBack = { currentScreen = "home" }
            )
            "profile" -> UserProfileScreen(
                onBack = { currentScreen = "home" },
                viewModel = authViewModel
            )
        }
    }
}
