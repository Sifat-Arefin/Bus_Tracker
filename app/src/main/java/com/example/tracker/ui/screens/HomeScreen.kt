package com.example.tracker.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tracker.R

private val HomeBg          = Color(0xFFFFFAED)
private val HomeAccent      = Color(0xFF8B1A3A)
private val HomeTextPrimary = Color(0xFF3D0A18)
private val HomeTextMuted   = Color(0xFF8B7355)

@Composable
fun HomeScreen(
    onDriverClick: () -> Unit,
    onUserClick: () -> Unit,
    onScheduleClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(HomeBg)
            .systemBarsPadding() // Ensures content is not cut off by status or navigation bars
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 25.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // Banner image
            Image(
                painter = painterResource(id = R.drawable.home_image),
                contentDescription = "Bus Tracker Banner",
                modifier = Modifier.size(310.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Title
            Text(
                text = "Bus Tracker",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = HomeTextPrimary
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "RUET Campus Bus Service",
                fontSize = 13.sp,
                color = HomeTextMuted,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Driver button
            Button(
                onClick = onDriverClick,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = HomeAccent)
            ) {
                Text(
                    text = "Share Live Location (Driver)",
                    fontSize = 15.sp,
                    color = Color.White,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // User button
            Button(
                onClick = onUserClick,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = HomeAccent)
            ) {
                Text(
                    text = "See Locations of Buses (User)",
                    fontSize = 15.sp,
                    color = Color.White,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Schedule button
            Button(
                onClick = onScheduleClick,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = HomeAccent)
            ) {
                Text(
                    text = "Schedule",
                    fontSize = 15.sp,
                    color = Color.White,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}
