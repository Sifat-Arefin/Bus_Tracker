package com.example.tracker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(
    onDriverClick: () -> Unit,
    onUserClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Bus Tracker",
            style = MaterialTheme.typography.headlineLarge
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onDriverClick,
            modifier = Modifier.fillMaxWidth(0.7f)
        ) {
            Text("Share Live Location (Driver)")
        }
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onUserClick,
            modifier = Modifier.fillMaxWidth(0.7f)
        ) {
            Text("See Locations of Buses (User)")
        }
    }
}
