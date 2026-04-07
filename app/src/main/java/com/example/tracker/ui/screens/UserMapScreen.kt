package com.example.tracker.ui.screens

import android.annotation.SuppressLint
import android.location.Location
import android.os.Looper
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.tracker.data.remote.FirebaseDataSource
import com.google.android.gms.location.*
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polyline
import java.text.SimpleDateFormat
import java.util.*

@SuppressLint("MissingPermission")
@Composable
fun UserMapScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val firebaseDataSource = remember { FirebaseDataSource() }
    val busLocations by firebaseDataSource.getAllBusLocations().collectAsState(initial = emptyList())
    
    var selectedBusId by remember { mutableStateOf<String?>(null) }
    val mapView = remember { MapView(context) }
    
    // User location state
    var userLocation by remember { mutableStateOf<Location?>(null) }
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    // Request User Location updates
    LaunchedEffect(Unit) {
        val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000)
            .setMinUpdateIntervalMillis(2000)
            .build()
        
        val locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                userLocation = locationResult.lastLocation
            }
        }
        
        fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, Looper.getMainLooper())
    }
    
    LaunchedEffect(mapView) {
        org.osmdroid.config.Configuration.getInstance().load(context, context.getSharedPreferences("osm", 0))
        mapView.setTileSource(TileSourceFactory.MAPNIK)
        mapView.setMultiTouchControls(true)
        mapView.controller.setZoom(15.0)
    }

    LaunchedEffect(busLocations, selectedBusId, userLocation) {
        mapView.overlays.clear()
        
        // Add User Marker
        userLocation?.let { loc ->
            val userMarker = Marker(mapView)
            userMarker.position = GeoPoint(loc.latitude, loc.longitude)
            userMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
            userMarker.title = "You"
            // Fixed the unresolved R reference by using a system drawable or null (OSM will use default)
            userMarker.icon = context.getDrawable(android.R.drawable.ic_menu_mylocation)
            mapView.overlays.add(userMarker)
        }
        
        busLocations.forEach { bus ->
            val busPoint = GeoPoint(bus.latitude, bus.longitude)
            val marker = Marker(mapView)
            marker.position = busPoint
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            marker.title = bus.id
            marker.setOnMarkerClickListener { m, _ ->
                selectedBusId = m.title
                true
            }
            mapView.overlays.add(marker)
            
            // Draw Distance Line to selected bus
            if (bus.id == selectedBusId && userLocation != null) {
                val line = Polyline()
                line.addPoint(GeoPoint(userLocation!!.latitude, userLocation!!.longitude))
                line.addPoint(busPoint)
                line.outlinePaint.color = android.graphics.Color.BLUE
                line.outlinePaint.strokeWidth = 5f
                mapView.overlays.add(line)
                
                mapView.controller.animateTo(busPoint)
            }
        }
        
        if (selectedBusId == null && busLocations.isNotEmpty()) {
            selectedBusId = busLocations.first().id
        }
        
        mapView.invalidate()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(0.6f)) {
            AndroidView(factory = { mapView }, modifier = Modifier.fillMaxSize())
            Button(
                onClick = onBack,
                modifier = Modifier.padding(16.dp).align(Alignment.TopStart),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f), contentColor = MaterialTheme.colorScheme.onSurface),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                shape = RoundedCornerShape(8.dp)
            ) { Text("Back") }
        }

        Surface(
            modifier = Modifier.weight(0.4f),
            color = MaterialTheme.colorScheme.surfaceVariant,
            tonalElevation = 8.dp
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Nearby Buses", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.align(Alignment.CenterHorizontally))
                Spacer(modifier = Modifier.height(12.dp))

                if (busLocations.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                } else {
                    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(busLocations) { bus ->
                            val isSelected = bus.id == selectedBusId
                            val distance = userLocation?.let { loc ->
                                val results = FloatArray(1)
                                Location.distanceBetween(loc.latitude, loc.longitude, bus.latitude, bus.longitude, results)
                                String.format(Locale.US, "%.2f km", results[0] / 1000)
                            } ?: "Unknown dist."

                            Card(
                                modifier = Modifier.fillMaxWidth().clickable { selectedBusId = bus.id },
                                colors = CardDefaults.cardColors(containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
                            ) {
                                Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column {
                                        Text(bus.id, fontWeight = FontWeight.Bold)
                                        Text("Distance: $distance", style = MaterialTheme.typography.labelSmall, color = if(isSelected) MaterialTheme.colorScheme.primary else Color.Gray)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        val time = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date(bus.timestamp))
                                        Text("Synced: $time", style = MaterialTheme.typography.labelSmall)
                                        Text("${String.format(Locale.US, "%.4f", bus.latitude)}, ${String.format(Locale.US, "%.4f", bus.longitude)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)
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
