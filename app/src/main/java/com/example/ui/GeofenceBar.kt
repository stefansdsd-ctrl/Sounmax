package com.example.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.GeofenceProfiles
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@Composable
fun GeofenceBar() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val profiles = remember { GeofenceProfiles(context) }
    var status by remember { mutableStateOf("Zones: ${profiles.loadZones().size}") }

    Column(Modifier.padding(12.dp).fillMaxWidth()) {
        Text("Geofence Zones", style = MaterialTheme.typography.titleSmall)
        Text(status, style = MaterialTheme.typography.bodySmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                    scope.launch {
                        try {
                            val loc = LocationServices.getFusedLocationProviderClient(context).lastLocation.await()
                            if (loc != null) {
                                profiles.addHomeZone(loc.latitude, loc.longitude)
                                status = "Home zone set"
                            } else status = "No location"
                        } catch (e: Exception) { status = "Error: ${e.message}" }
                    }
                } else status = "Location permission needed"
            }) { Text("Set Home") }
            Button(onClick = {
                if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                    scope.launch {
                        try {
                            val loc = LocationServices.getFusedLocationProviderClient(context).lastLocation.await()
                            if (loc != null) {
                                profiles.addWorkZone(loc.latitude, loc.longitude)
                                status = "Work zone set"
                            } else status = "No location"
                        } catch (e: Exception) { status = "Error: ${e.message}" }
                    }
                } else status = "Location permission needed"
            }) { Text("Set Work") }
        }
    }
}
