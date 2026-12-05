package com.example.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ble.CodecStatusMonitor
import kotlinx.coroutines.delay

@Composable
fun CodecStatusBar(
    monitor: CodecStatusMonitor,
    modifier: Modifier = Modifier
) {
    val codec by monitor.codecName.collectAsState()
    val sampleRate by monitor.sampleRate.collectAsState()

    LaunchedEffect(Unit) {
        while (true) {
            monitor.refresh()
            delay(5000)
        }
    }

    Card(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Codec", style = MaterialTheme.typography.labelMedium)
                Text(codec, style = MaterialTheme.typography.bodyLarge)
            }
            if (sampleRate > 0) {
                Text("${sampleRate / 1000} kHz",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
