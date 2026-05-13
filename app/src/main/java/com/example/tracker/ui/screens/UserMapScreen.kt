package com.example.tracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tracker.data.remote.FirebaseDataSource
import com.example.tracker.domain.model.BusLocation
import com.example.tracker.ui.viewModel.AuthViewModel
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.text.SimpleDateFormat
import java.util.*

private val UBg          = Color(0xFFFFF8ED)
private val UAccent      = Color(0xFF8B1A3A)
private val UAccentLight = Color(0xFFB05070)
private val UTextPrim    = Color(0xFF3D0A18)
private val UTextMuted   = Color(0xFF8B7355)
private val UCardBg      = Color(0xFFFEF7DB)

@Composable
fun UserMapScreen(
    onBack: () -> Unit,
    onLogout: () -> Unit,
    authViewModel: AuthViewModel = viewModel()
) {
    val context = LocalContext.current
    val firebaseDataSource = remember { FirebaseDataSource() }
    val liveLocations by firebaseDataSource.getAllBusLocations().collectAsState(initial = emptyList())
    val userDetails by authViewModel.userDetails.collectAsState()

    var selectedBusId by remember { mutableStateOf<String?>(null) }
    val mapView = remember { MapView(context) }

    LaunchedEffect(Unit) {
        authViewModel.fetchUserDetails()
    }

    LaunchedEffect(mapView) {
        org.osmdroid.config.Configuration.getInstance()
            .load(context, context.getSharedPreferences("osm", 0))
        mapView.setTileSource(TileSourceFactory.MAPNIK)
        mapView.setMultiTouchControls(true)
        mapView.controller.setZoom(15.0)
    }

    LaunchedEffect(liveLocations, selectedBusId) {
        mapView.overlays.clear()
        liveLocations.forEach { bus ->
            val marker = Marker(mapView)
            marker.position = GeoPoint(bus.latitude, bus.longitude)
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            marker.title = bus.id
            marker.snippet = bus.driverName
            marker.setOnMarkerClickListener { m, _ -> selectedBusId = m.title; true }
            mapView.overlays.add(marker)
            if (bus.id == selectedBusId)
                mapView.controller.animateTo(GeoPoint(bus.latitude, bus.longitude))
        }
        if (selectedBusId == null && liveLocations.isNotEmpty())
            selectedBusId = liveLocations.first().id
        mapView.invalidate()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(UBg)
            .systemBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
        ) {
            Spacer(Modifier.height(16.dp))


            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(UCardBg)
                        .clickable { onBack() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = UAccent, modifier = Modifier.size(20.dp))
                }

                Text(
                    "Live Tracker",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = UTextPrim
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (liveLocations.isNotEmpty())
                                    Brush.horizontalGradient(listOf(UAccent, UAccentLight))
                                else
                                    Brush.horizontalGradient(listOf(Color(0xFFE8E0CC), Color(0xFFE8E0CC)))
                            )
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.size(6.dp).clip(CircleShape)
                                    .background(if (liveLocations.isNotEmpty()) Color(0xFF4CAF50) else UTextMuted)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                "${liveLocations.size} LIVE",
                                color = if (liveLocations.isNotEmpty()) Color.White else UTextMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                        }
                    }

                    Spacer(Modifier.width(8.dp))

                    IconButton(onClick = {
                        authViewModel.logout()
                        onLogout()
                    }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Logout",
                            tint = UAccent
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // User Info Section
            userDetails?.let { user ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = UCardBg)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(UAccent, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(user.name, fontWeight = FontWeight.Bold, color = UTextPrim, fontSize = 14.sp)
                            Text(user.phone, color = UTextMuted, fontSize = 12.sp)
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .shadow(12.dp, RoundedCornerShape(28.dp))
                    .clip(RoundedCornerShape(28.dp))
            ) {
                AndroidView(factory = { mapView }, modifier = Modifier.fillMaxSize())
            }

            Spacer(Modifier.height(16.dp))

            Text(
                "🚌  Active Buses",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp,
                color = UAccent
            )

            Spacer(Modifier.height(10.dp))

            if (liveLocations.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(UCardBg),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = UAccent, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.height(8.dp))
                        Text("Waiting for buses...", color = UTextMuted, fontSize = 13.sp)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.navigationBarsPadding(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(liveLocations) { bus ->
                        LiveBusCard(
                            bus = bus,
                            isSelected = bus.id == selectedBusId,
                            onClick = { selectedBusId = bus.id }
                        )
                    }
                    item { Spacer(Modifier.height(8.dp)) }
                }
            }
        }
    }
}

@Composable
private fun LiveBusCard(
    bus: BusLocation,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val time = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date(bus.timestamp))

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(if (isSelected) 10.dp else 4.dp, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .background(
                if (isSelected)
                    Brush.horizontalGradient(listOf(Color(0xFF8B1A3A), Color(0xFFB05070)))
                else
                    Brush.horizontalGradient(listOf(Color(0xFFFFF3E0), Color(0xFFFEF7DB)))
            )
            .clickable { onClick() }
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected)
                            Brush.radialGradient(listOf(Color.White.copy(0.2f), Color.White.copy(0.2f)))
                        else
                            Brush.radialGradient(listOf(Color(0xFFE8C8CF), Color(0xFFF5EDD8)))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.LocationOn,
                    null,
                    tint = if (isSelected) Color.White else UAccent,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(Modifier.width(14.dp))

            // Bus info
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(
                                if (isSelected) Color.White.copy(0.2f) else Color(0xFF4CAF50).copy(0.15f)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(5.dp).clip(CircleShape).background(Color(0xFF4CAF50)))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                "ONLINE",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isSelected) Color.White else Color(0xFF2E7D32),
                                letterSpacing = 0.8.sp
                            )
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))

                Text(
                    bus.id,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = if (isSelected) Color.White else UTextPrim
                )

                Text(
                    "Updated $time",
                    fontSize = 10.sp,
                    color = if (isSelected) Color.White.copy(0.65f) else UTextMuted
                )
            }

            // Driver column
            Column(horizontalAlignment = Alignment.End) {
                if (bus.driverName.isNotEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Person, null,
                            tint = if (isSelected) Color.White.copy(0.75f) else UAccent,
                            modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(3.dp))
                        Text(
                            bus.driverName,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else UTextPrim
                        )
                    }
                }
                if (bus.driverPhone.isNotEmpty()) {
                    Spacer(Modifier.height(3.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Phone, null,
                            tint = if (isSelected) Color.White.copy(0.6f) else UTextMuted,
                            modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(3.dp))
                        Text(
                            bus.driverPhone,
                            fontSize = 11.sp,
                            color = if (isSelected) Color.White.copy(0.75f) else UTextMuted
                        )
                    }
                }
            }
        }
    }
}
