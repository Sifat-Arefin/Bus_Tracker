package com.example.tracker.ui.screens

import android.annotation.SuppressLint
import android.os.Looper
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tracker.data.remote.FirebaseDataSource
import com.example.tracker.utils.PermissionUtils
import com.google.android.gms.location.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DriverScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val firebaseDataSource = remember { FirebaseDataSource() }
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    
    val deviceId = remember { 
        Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID).take(6).uppercase() 
    }
    
    var busName by remember { mutableStateOf("Bus-$deviceId") }
    var isSharing by remember { mutableStateOf(false) }
    var lastKnownLocation by remember { mutableStateOf("Waiting for GPS...") }
    var lastSyncTime by remember { mutableStateOf("") }
    
    val locationCallback = remember {
        object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                locationResult.lastLocation?.let { location ->
                    val lat = location.latitude
                    val lng = location.longitude
                    val time = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
                    
                    // Update UI with 6 decimal precision
                    lastKnownLocation = "Lat: ${String.format(Locale.US, "%.6f", lat)}\nLng: ${String.format(Locale.US, "%.6f", lng)}"
                    lastSyncTime = "Last Sync: $time"
                    
                    firebaseDataSource.updateLocation(busName, lat, lng)
                }
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions.values.all { it }
        if (granted) {
            startLocationUpdates(fusedLocationClient, locationCallback)
            isSharing = true
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Driver Mode", style = MaterialTheme.typography.headlineMedium)
        Text(text = "Device ID: $deviceId", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
        
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = busName,
            onValueChange = { if(!isSharing) busName = it },
            label = { Text("Bus Name") },
            modifier = Modifier.fillMaxWidth(0.8f),
            enabled = !isSharing
        )

        Spacer(modifier = Modifier.height(24.dp))
        
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (isSharing) "SHARING: $busName" else "OFFLINE",
                    color = if (isSharing) Color(0xFF4CAF50) else Color.Red,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = lastKnownLocation,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                if (isSharing) {
                    Text(text = lastSyncTime, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                }
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Button(
            onClick = {
                if (isSharing) {
                    fusedLocationClient.removeLocationUpdates(locationCallback)
                    firebaseDataSource.removeLocation(busName)
                    isSharing = false
                    lastKnownLocation = "Tracking Stopped"
                } else {
                    if (PermissionUtils.hasLocationPermission(context)) {
                        startLocationUpdates(fusedLocationClient, locationCallback)
                        isSharing = true
                    } else {
                        permissionLauncher.launch(PermissionUtils.locationPermissions)
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(0.8f),
            colors = ButtonDefaults.buttonColors(containerColor = if (isSharing) Color.Red else MaterialTheme.colorScheme.primary)
        ) {
            Text(if (isSharing) "Stop Sharing" else "Start Sharing")
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        TextButton(onClick = onBack) { Text("Back") }
    }

    DisposableEffect(Unit) {
        onDispose {
            fusedLocationClient.removeLocationUpdates(locationCallback)
            if (isSharing) firebaseDataSource.removeLocation(busName)
        }
    }
}

@SuppressLint("MissingPermission")
private fun startLocationUpdates(client: FusedLocationProviderClient, callback: LocationCallback) {
    val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 1000)
        .setMinUpdateIntervalMillis(1000)
        .build()
    client.requestLocationUpdates(request, callback, Looper.getMainLooper())
}
