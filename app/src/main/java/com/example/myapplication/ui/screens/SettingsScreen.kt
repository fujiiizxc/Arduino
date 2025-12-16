package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.model.LatLng

@Composable
fun SettingsScreen(modifier: Modifier = Modifier) {
    var homeLocation by remember { mutableStateOf<LatLng?>(null) }
    var geofenceRadius by remember { mutableStateOf(100f) } // meters
    var alertsEnabled by remember { mutableStateOf(true) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Settings",
            style = MaterialTheme.typography.headlineMedium
        )

        // Home Location Section
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Home Location",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))

                homeLocation?.let { location ->
                    Text("Latitude: ${location.latitude}")
                    Text("Longitude: ${location.longitude}")
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            // TODO: Open map to set location
                            homeLocation = LatLng(25.0330, 121.5654) // Mock location
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(if (homeLocation == null) "Set Home" else "Change Home")
                    }

                    if (homeLocation != null) {
                        OutlinedButton(
                            onClick = { homeLocation = null },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Remove")
                        }
                    }
                }
            }
        }

        // Geofence Settings
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Safe Zone",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))

                Text("Radius: ${geofenceRadius.toInt()} meters")
                Slider(
                    value = geofenceRadius,
                    onValueChange = { geofenceRadius = it },
                    valueRange = 50f..1000f,
                    steps = 19
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("50m", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.weight(1f))
                    Text("1000m", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        // Alert Settings
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Alerts",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Enable SMS alerts when pet leaves safe zone")
                    Spacer(modifier = Modifier.weight(1f))
                    Switch(
                        checked = alertsEnabled,
                        onCheckedChange = { alertsEnabled = it }
                    )
                }
            }
        }

        // Save Button
        Button(
            onClick = {
                // TODO: Save settings to preferences/database
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text("Save Settings")
        }
    }
}
