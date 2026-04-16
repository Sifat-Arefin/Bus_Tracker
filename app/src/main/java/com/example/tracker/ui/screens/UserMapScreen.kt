package com.example.tracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.tracker.data.remote.FirebaseDataSource
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.text.SimpleDateFormat
import java.util.*

private val UBg         = Color(0xFFFFFAED)
private val UAccent     = Color(0xFF8B1A3A)
private val UTextPrim   = Color(0xFF3D0A18)
private val UTextMuted  = Color(0xFF8B7355)
private val UCardBg     = Color(0xFFFEF7DB)
private val UCardSel    = Color(0xFFE8C8CF)

@Composable
fun UserMapScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val firebaseDataSource = remember { FirebaseDataSource() }
    val busLocations by firebaseDataSource.getAllBusLocations().collectAsState(initial = emptyList())

    var selectedBusId by remember { mutableStateOf<String?>(null) }
    val mapView = remember { MapView(context) }

    LaunchedEffect(mapView) {
        org.osmdroid.config.Configuration.getInstance().load(context, context.getSharedPreferences("osm", 0))
        mapView.setTileSource(TileSourceFactory.MAPNIK)
        mapView.setMultiTouchControls(true)
        mapView.controller.setZoom(15.0)
    }

    LaunchedEffect(busLocations, selectedBusId) {
        mapView.overlays.clear()

        busLocations.forEach { bus ->
            val marker = Marker(mapView)
            marker.position = GeoPoint(bus.latitude, bus.longitude)
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            marker.title = bus.id
            marker.snippet = "Driver: ${bus.driverName}\nPhone: ${bus.driverPhone}"
            marker.setOnMarkerClickListener { m, _ ->
                selectedBusId = m.title
                true
            }
            mapView.overlays.add(marker)

            if (bus.id == selectedBusId) {
                mapView.controller.animateTo(GeoPoint(bus.latitude, bus.longitude))
            }
        }

        if (selectedBusId == null && busLocations.isNotEmpty()) {
            selectedBusId = busLocations.first().id
        }

        mapView.invalidate()
    }

    Column(modifier = Modifier.fillMaxSize().background(UBg)) {

        //Map
        Box(modifier = Modifier.weight(0.55f)) {
            AndroidView(factory = { mapView }, modifier = Modifier.fillMaxSize())

            // Adaptive Back Button
            Surface(
                modifier = Modifier
                    .padding(16.dp)
                    .statusBarsPadding()
                    .align(Alignment.TopStart),
                shape = RoundedCornerShape(8.dp),
                color = UCardBg.copy(alpha = 0.95f),
                shadowElevation = 4.dp
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = UAccent
                    )
                }
            }
        }

        // Bus list
        Surface(
            modifier = Modifier
                .weight(0.45f)
                .navigationBarsPadding(),
            color = UBg,
            tonalElevation = 8.dp
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Tracked Buses",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = UAccent,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (busLocations.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = UAccent)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(busLocations) { bus ->
                            val isSelected = bus.id == selectedBusId
                            val time = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date(bus.timestamp))

                            Card(
                                modifier = Modifier.fillMaxWidth().clickable { selectedBusId = bus.id },
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) UCardSel else UCardBg
                                ),
                                elevation = CardDefaults.cardElevation(if (isSelected) 4.dp else 1.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                bus.id,
                                                fontWeight = FontWeight.Bold,
                                                color = UTextPrim,
                                                fontSize = 16.sp
                                            )
                                            Text(
                                                "Synced: $time",
                                                fontSize = 11.sp,
                                                color = UTextMuted
                                            )
                                        }
                                        
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = null,
                                            tint = if (isSelected) UAccent else UTextMuted,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    
                                    if (bus.driverName.isNotEmpty() || bus.driverPhone.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        HorizontalDivider(color = UTextMuted.copy(alpha = 0.2f), thickness = 0.5.dp)
                                        Spacer(modifier = Modifier.height(10.dp))
                                        
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Person, null, modifier = Modifier.size(14.dp), tint = UAccent)
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = if (bus.driverName.isEmpty()) "Unknown Driver" else bus.driverName,
                                                fontSize = 13.sp,
                                                color = UTextPrim,
                                                fontWeight = FontWeight.Medium
                                            )
                                        }
                                        
                                        Spacer(modifier = Modifier.height(4.dp))
                                        
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Phone, null, modifier = Modifier.size(14.dp), tint = UAccent)
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = if (bus.driverPhone.isEmpty()) "No contact" else bus.driverPhone,
                                                fontSize = 13.sp,
                                                color = UTextMuted
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
