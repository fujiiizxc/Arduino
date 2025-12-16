package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.myapplication.data.model.LocationData
import com.example.myapplication.data.model.PetData
import com.example.myapplication.data.model.TrackingEvent
import com.example.myapplication.ui.components.StatusCard
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import kotlin.math.*

@Composable
fun TrackingDashboard(modifier: Modifier = Modifier) {
    var currentLocation by remember { mutableStateOf<LocationData?>(null) }
    var petData by remember { mutableStateOf<PetData?>(null) }
    var homeLocation by remember { mutableStateOf<LatLng?>(null) }
    var events by remember { mutableStateOf(listOf<TrackingEvent>()) }

    // Mock data for demonstration
    LaunchedEffect(Unit) {
        // Simulate receiving location data
        currentLocation = LocationData(
            latitude = 25.0330,
            longitude = 121.5654,
            speed = 45.6f,
            altitude = 150.5,
            batteryLevel = 85,
            gsmSignalStrength = 15,
            satelliteCount = 12
        )

        // Mock pet data
        petData = PetData(
            name = "Buddy",
            breed = "Golden Retriever",
            age = 36, // 3 years
            color = "Golden"
        )

        // Mock home location
        homeLocation = LatLng(25.0320, 121.5640)

        events = listOf(
            TrackingEvent(
                type = TrackingEvent.EventType.LOCATION_UPDATE,
                message = "Location updated successfully"
            ),
            TrackingEvent(
                type = TrackingEvent.EventType.GSM_SIGNAL_WEAK,
                message = "GSM signal strength: 15"
            )
        )
    }

    // Calculate distance from home
    val distanceFromHome = remember(currentLocation, homeLocation) {
        if (currentLocation != null && homeLocation != null) {
            calculateDistance(
                LatLng(currentLocation!!.latitude, currentLocation!!.longitude),
                homeLocation!!
            )
        } else null
    }

    // Determine pet status
    val petStatus = remember(distanceFromHome, homeLocation) {
        if (homeLocation == null) "No Home Set" else if (distanceFromHome == null) "Unknown" else "Safe"
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Pet Info Header
        petData?.let { pet ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Pet photo placeholder
                    Surface(
                        modifier = Modifier.size(60.dp),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("🐕", style = MaterialTheme.typography.headlineMedium)
                        }
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = pet.name,
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = "${pet.breed ?: "Unknown Breed"} • ${pet.displayAge ?: "Age unknown"}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = petStatus,
                            style = MaterialTheme.typography.titleMedium,
                            color = when (petStatus) {
                                "Safe" -> Color.Green
                                "Outside Zone" -> Color.Red
                                else -> Color.Gray
                            }
                        )
                        distanceFromHome?.let { distance ->
                            Text(
                                text = "${"%.1f".format(distance)} km from home",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Status Cards Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatusCard(
                title = "GPS",
                value = if (currentLocation?.satelliteCount ?: 0 > 0) "● Connected" else "○ Disconnected",
                color = if (currentLocation?.satelliteCount ?: 0 > 0) Color.Green else Color.Red,
                modifier = Modifier.weight(1f)
            )

            StatusCard(
                title = "GSM",
                value = "${currentLocation?.gsmSignalStrength ?: 0}",
                color = Color.Blue,
                modifier = Modifier.weight(1f)
            )

            StatusCard(
                title = "Battery",
                value = "${currentLocation?.batteryLevel ?: 0}%",
                color = Color.Yellow,
                modifier = Modifier.weight(1f)
            )

            StatusCard(
                title = "Satellites",
                value = "${currentLocation?.satelliteCount ?: 0}",
                color = Color.Magenta,
                modifier = Modifier.weight(1f)
            )
        }

        // Google Maps View
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .padding(horizontal = 16.dp)
        ) {
            currentLocation?.let { location ->
                val petLocation = LatLng(location.latitude, location.longitude)
                val cameraPositionState = rememberCameraPositionState {
                    position = CameraPosition.fromLatLngZoom(petLocation, 15f)
                }

                GoogleMap(
                    modifier = Modifier.fillMaxSize(),
                    cameraPositionState = cameraPositionState
                ) {
                    Marker(
                        state = MarkerState(position = petLocation),
                        title = "Pet Location",
                        snippet = "Speed: ${location.speed} km/h"
                    )
                }
            } ?: run {
                // Show loading when no location
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        }

        // Current Location Info
        currentLocation?.let { location ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Current Location",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Latitude: ${location.latitude}")
                    Text("Longitude: ${location.longitude}")
                    Text("Speed: ${location.speed} km/h")
                    Text("Altitude: ${location.altitude} m")
                    Text("Last Update: ${location.formattedTimestamp}")
                }
            }
        }

        // Event Log
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Text(
                    text = "Event Log",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(16.dp)
                )

                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(events) { event ->
                        EventLogItem(event = event)
                    }
                }
            }
        }
    }
}

@Composable
private fun EventLogItem(event: TrackingEvent) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val icon = when (event.type) {
            TrackingEvent.EventType.GEOFENCE_ENTER -> "🚪"
            TrackingEvent.EventType.GEOFENCE_EXIT -> "🚶"
            TrackingEvent.EventType.GPS_SIGNAL_LOST -> "📡"
            TrackingEvent.EventType.BATTERY_LOW -> "🔋"
            else -> "📍"
        }

        Text(text = icon, modifier = Modifier.padding(end = 8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = event.message, style = MaterialTheme.typography.bodyMedium)
            Text(
                text = event.formattedTimestamp,
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }
    }
}

// Calculate distance between two LatLng points using Haversine formula
private fun calculateDistance(point1: LatLng, point2: LatLng): Float {
    val earthRadius = 6371.0 // Earth's radius in kilometers

    val lat1Rad = Math.toRadians(point1.latitude)
    val lat2Rad = Math.toRadians(point2.latitude)
    val deltaLatRad = Math.toRadians(point2.latitude - point1.latitude)
    val deltaLngRad = Math.toRadians(point2.longitude - point1.longitude)

    val a = sin(deltaLatRad / 2).pow(2) +
            cos(lat1Rad) * cos(lat2Rad) * sin(deltaLngRad / 2).pow(2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))

    return (earthRadius * c).toFloat()
}
