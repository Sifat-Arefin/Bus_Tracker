package com.example.tracker.ui.screens

import android.view.MotionEvent
import androidx.compose.foundation.background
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
import com.example.tracker.domain.model.BusLocation
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.text.SimpleDateFormat
import java.util.*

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
                Text(text = "Tracked Buses (OSM)", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.align(Alignment.CenterHorizontally))
                Spacer(modifier = Modifier.height(12.dp))

                if (busLocations.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                } else {
                    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(busLocations) { bus ->
                            val isSelected = bus.id == selectedBusId
                            val time = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date(bus.timestamp))
                            Card(
                                modifier = Modifier.fillMaxWidth().clickable { selectedBusId = bus.id },
                                colors = CardDefaults.cardColors(containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
                            ) {
                                Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column {
                                        Text(bus.id, fontWeight = FontWeight.Bold)
                                        Text("Synced: $time", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("${String.format(Locale.US, "%.6f", bus.latitude)}\n${String.format(Locale.US, "%.6f", bus.longitude)}", 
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
