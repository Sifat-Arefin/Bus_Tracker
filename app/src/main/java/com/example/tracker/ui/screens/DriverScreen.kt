package com.example.tracker.ui.screens

import android.annotation.SuppressLint
import android.os.Looper
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tracker.data.remote.FirebaseDataSource
import com.example.tracker.ui.viewModel.AuthViewModel
import com.example.tracker.utils.PermissionUtils
import com.google.android.gms.location.*
import java.text.SimpleDateFormat
import java.util.*

private val DBg          = Color(0xFFFFF8ED)
private val DAccent      = Color(0xFF8B1A3A)
private val DAccentLight = Color(0xFFB05070)
private val DTextPrim    = Color(0xFF3D0A18)
private val DTextMuted   = Color(0xFF8B7355)
private val DCardBg      = Color(0xFFFEF7DB)
private val DChipPast    = Color(0xFFE8E0CC)

private val busOptions = listOf(
    "Court Route",
    "Charghat More Route",
    "Katakhali Route",
    "Amchattar & Nawdapara Route",
    "Female Students Route",
    "Campus Trip Route"
)

@Composable
fun DriverScreen(
    onBack: () -> Unit,
    onLogout: () -> Unit,
    authViewModel: AuthViewModel = viewModel()
) {
    val context = LocalContext.current
    val firebaseDataSource = remember { FirebaseDataSource() }
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    val userDetails by authViewModel.userDetails.collectAsState()

    LaunchedEffect(Unit) {
        authViewModel.fetchUserDetails()
    }

    var selectedBus by remember { mutableStateOf(busOptions[0]) }
    var isSharing by remember { mutableStateOf(false) }
    var lastKnownLocation by remember { mutableStateOf("") }
    var lastSyncTime by remember { mutableStateOf("") }

    val locationCallback = remember(selectedBus, userDetails) {
        object : LocationCallback() {
            override fun onLocationResult(r: LocationResult) {
                r.lastLocation?.let { loc ->
                    val time = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
                    lastKnownLocation = "${String.format(Locale.US, "%.5f", loc.latitude)},  ${String.format(Locale.US, "%.5f", loc.longitude)}"
                    lastSyncTime = time
                    firebaseDataSource.updateLocation(
                        selectedBus, 
                        loc.latitude, 
                        loc.longitude, 
                        userDetails?.name ?: "Unknown Driver", 
                        userDetails?.phone ?: ""
                    )
                }
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        if (perms.values.all { it }) {
            startLocationUpdates(fusedLocationClient, locationCallback)
            isSharing = true
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            fusedLocationClient.removeLocationUpdates(locationCallback)
            if (isSharing) firebaseDataSource.removeLocation(selectedBus)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DBg)
            .systemBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(16.dp))

            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(DCardBg)
                            .clickable { onBack() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = DAccent, modifier = Modifier.size(20.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Text("Driver Portal", fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = DTextPrim)
                }

                // Logout Button
                IconButton(onClick = {
                    if (isSharing) {
                        fusedLocationClient.removeLocationUpdates(locationCallback)
                        firebaseDataSource.removeLocation(selectedBus)
                    }
                    authViewModel.logout()
                    onLogout()
                }) {
                    Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Logout", tint = DAccent)
                }
            }

            Spacer(Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.horizontalGradient(listOf(DAccent, DAccentLight))
                    )
                    .padding(20.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (isSharing) Color(0xFF4CAF50) else Color.White.copy(0.4f))
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            if (isSharing) "LIVE" else "OFFLINE",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    Text(
                        selectedBus,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        textAlign = TextAlign.Center
                    )

                    AnimatedVisibility(visible = isSharing && lastKnownLocation.isNotEmpty()) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Spacer(Modifier.height(12.dp))
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color.White.copy(0.15f))
                                    .padding(12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.LocationOn, null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.height(4.dp))
                                    Text(lastKnownLocation, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
                                    Text("Last sync: $lastSyncTime", color = Color.White.copy(0.65f), fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(22.dp))

            if (!isSharing) {
                Column(Modifier.fillMaxWidth()) {
                    Text("Select Your Bus", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = DTextMuted, letterSpacing = 0.5.sp)
                    Spacer(Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(busOptions) { bus ->
                            val selected = bus == selectedBus
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) DAccent else DCardBg)
                                    .border(1.dp, if (selected) DAccent else DChipPast, RoundedCornerShape(12.dp))
                                    .clickable { selectedBus = bus }
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    bus,
                                    color = if (selected) Color.White else DTextPrim,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                userDetails?.let { user ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = DCardBg)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(DAccent, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Person, null, tint = Color.White)
                            }
                            Spacer(Modifier.width(16.dp))
                            Column {
                                Text(user.name, fontWeight = FontWeight.Bold, color = DTextPrim)
                                Text(user.phone, color = DTextMuted, fontSize = 14.sp)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(28.dp))
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (isSharing)
                            Brush.horizontalGradient(listOf(Color(0xFFB00020), Color(0xFFD32F2F)))
                        else
                            Brush.horizontalGradient(listOf(DAccent, DAccentLight))
                    )
                    .clickable {
                        if (isSharing) {
                            fusedLocationClient.removeLocationUpdates(locationCallback)
                            firebaseDataSource.removeLocation(selectedBus)
                            isSharing = false
                            lastKnownLocation = ""
                            lastSyncTime = ""
                        } else {
                            if (PermissionUtils.hasLocationPermission(context)) {
                                startLocationUpdates(fusedLocationClient, locationCallback)
                                isSharing = true
                            } else {
                                permissionLauncher.launch(PermissionUtils.locationPermissions)
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (isSharing) "Stop Sharing Location" else "Go Live  →",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            Spacer(Modifier.height(24.dp))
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
