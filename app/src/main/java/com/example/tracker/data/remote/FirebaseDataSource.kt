package com.example.tracker.data.remote

import android.util.Log
import com.example.tracker.domain.model.BusLocation
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class FirebaseDataSource {
    private val database = FirebaseDatabase.getInstance("https://bus-tracker-1e678-default-rtdb.asia-southeast1.firebasedatabase.app")
        .getReference("buses")

    fun updateLocation(
        busId: String,
        latitude: Double,
        longitude: Double,
        driverName: String = "",
        driverPhone: String = ""
    ) {
        val busLocation = BusLocation(
            id = busId,
            latitude = latitude,
            longitude = longitude,
            timestamp = System.currentTimeMillis(),
            driverName = driverName,
            driverPhone = driverPhone
        )
        
        val busRef = database.child(busId)
        
        // Ensure that if the app is force closed or loses connection, the bus is removed from the map
        busRef.onDisconnect().removeValue()
        
        busRef.setValue(busLocation)
            .addOnSuccessListener {
                Log.d("FirebaseDataSource", "Location updated successfully for $busId")
            }
            .addOnFailureListener { e ->
                Log.e("FirebaseDataSource", "Failed to update location", e)
            }
    }

    fun removeLocation(busId: String) {
        database.child(busId).removeValue()
            .addOnSuccessListener {
                Log.d("FirebaseDataSource", "Location removed successfully for $busId")
            }
            .addOnFailureListener { e ->
                Log.e("FirebaseDataSource", "Failed to remove location", e)
            }
    }

    fun getAllBusLocations(): Flow<List<BusLocation>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val locations = snapshot.children.mapNotNull { it.getValue(BusLocation::class.java) }
                trySend(locations)
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("FirebaseDataSource", "Database listener cancelled", error.toException())
                close(error.toException())
            }
        }
        database.addValueEventListener(listener)
        awaitClose { database.removeEventListener(listener) }
    }
}
