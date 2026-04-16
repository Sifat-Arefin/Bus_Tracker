package com.example.tracker.ui.screens

import android.annotation.SuppressLint
import android.os.Looper
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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

private val DBg         = Color(0xFFFFFAED)
private val DAccent     = Color(0xFF8B1A3A)
private val DTextPrim   = Color(0xFF3D0A18)
private val DTextMuted  = Color(0xFF8B7355)
private val DCardBg     = Color(0xFFFEF7DB)
private val DChipPast   = Color(0xFFE8E0CC)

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
    var driverName by remember { mutableStateOf("") }
    var driverPhone by remember { mutableStateOf("") }
    
    var isSharing by remember { mutableStateOf(false) }
    var lastKnownLocation by remember { mutableStateOf("Waiting for GPS...") }
    var lastSyncTime by remember { mutableStateOf("") }

    val locationCallback = remember(busName, driverName, driverPhone) {
        object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                locationResult.lastLocation?.let { location ->
                    val lat = location.latitude
                    val lng = location.longitude
                    val time = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
                    lastKnownLocation = "Lat: ${String.format(Locale.US, "%.6f", lat)}\nLng: ${String.format(Locale.US, "%.6f", lng)}"
                    lastSyncTime = "Last Sync: $time"
                    firebaseDataSource.updateLocation(busName, lat, lng, driverName, driverPhone)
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

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = DBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(48.dp))
            
            Text(
                text = "Driver Mode",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = DTextPrim
            )
            Text(
                text = "Device ID: $deviceId",
                fontSize = 12.sp,
                color = DTextMuted
            )

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = busName,
                onValueChange = { if (!isSharing) busName = it },
                label = { Text("Bus Name / Number", color = DTextMuted) },
                modifier = Modifier.fillMaxWidth(0.9f),
                enabled = !isSharing,
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DAccent,
                    unfocusedBorderColor = DChipPast,
                    focusedLabelColor = DAccent,
                    cursorColor = DAccent
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = driverName,
                onValueChange = { if (!isSharing) driverName = it },
                label = { Text("Driver Name", color = DTextMuted) },
                modifier = Modifier.fillMaxWidth(0.9f),
                enabled = !isSharing,
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DAccent,
                    unfocusedBorderColor = DChipPast,
                    focusedLabelColor = DAccent,
                    cursorColor = DAccent
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = driverPhone,
                onValueChange = { if (!isSharing) driverPhone = it },
                label = { Text("Driver Phone Number", color = DTextMuted) },
                modifier = Modifier.fillMaxWidth(0.9f),
                enabled = !isSharing,
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DAccent,
                    unfocusedBorderColor = DChipPast,
                    focusedLabelColor = DAccent,
                    cursorColor = DAccent
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(0.9f),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                colors = CardDefaults.cardColors(containerColor = DCardBg)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isSharing) "SHARING ACTIVE" else "STATUS: OFFLINE",
                        color = if (isSharing) Color(0xFF2E7D32) else DAccent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    
                    if (isSharing) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = busName, fontWeight = FontWeight.SemiBold, color = DTextPrim)
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = lastKnownLocation,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = DTextPrim,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    if (isSharing) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = lastSyncTime,
                            fontSize = 11.sp,
                            color = DTextMuted
                        )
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
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isSharing) Color(0xFFB00020) else DAccent
                )
            ) {
                Text(
                    text = if (isSharing) "Stop Sharing" else "Start Sharing",
                    color = Color.White,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(onClick = onBack) {
                Text("Back to Home", color = DAccent, fontWeight = FontWeight.Bold)
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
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
