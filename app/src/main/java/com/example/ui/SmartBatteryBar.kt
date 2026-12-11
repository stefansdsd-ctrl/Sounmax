package com.example.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.data.SmartBatteryPredictor
import kotlinx.coroutines.delay

@Composable
fun SmartBatteryBar(currentLevel: Int, volumePercent: Int = 50, codecName: String = "AAC") {
    val context = LocalContext.current
    var eta by remember { mutableStateOf(0f) }
    var conf by remember { mutableStateOf("") }

    LaunchedEffect(currentLevel, volumePercent, codecName) {
        while (true) {
            eta = SmartBatteryPredictor.improvedEtaHours(context, currentLevel, volumePercent, codecName)
            conf = SmartBatteryPredictor.confidence(context)
            delay(30_000)
        }
    }

    Card(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
        Column(Modifier.padding(12.dp)) {
            Text("Slimme Battery ETA", style = MaterialTheme.typography.titleMedium)
            Text("~${if (eta < 0) "Laden" else "%.1f u".format(eta)}", style = MaterialTheme.typography.bodyLarge)
            LinearProgressIndicator(
                progress = { (currentLevel / 100f).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            )
            Text("Zekerheid: $conf", style = MaterialTheme.typography.bodySmall)
            Text("Rekening met volume, codec, spatial/ANC", style = MaterialTheme.typography.bodySmall)
        }
    }
}