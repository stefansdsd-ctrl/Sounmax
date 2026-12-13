package com.example.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import com.example.ai.TunerNet
import com.example.ui.theme.ImmersiveSurface
import com.example.ui.theme.ImmersiveTextPrimary
import com.example.ui.theme.ImmersiveTextSecondary
import com.example.ui.theme.ImmersiveLavenderAccent

@Composable
fun NetworkQualityBar(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var label by remember { mutableStateOf(TunerNet.label(context)) }
    var score by remember { mutableStateOf(TunerNet.qualityScore(context)) }

    DisposableEffect(Unit) {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val cb = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                label = TunerNet.label(context)
                score = TunerNet.qualityScore(context)
            }
            override fun onLost(network: Network) {
                label = TunerNet.label(context)
                score = TunerNet.qualityScore(context)
            }
            override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
                label = TunerNet.label(context)
                score = TunerNet.qualityScore(context)
            }
        }
        runCatching { cm.registerDefaultNetworkCallback(cb) }
        onDispose { runCatching { cm.unregisterNetworkCallback(cb) } }
    }

    val scoreColor = when {
        score >= 70 -> Color(0xFF4CAF50) // groen
        score >= 40 -> Color(0xFFFFC107) // geel
        else -> Color(0xFFF44336) // rood
    }

    Card(
        modifier = modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = ImmersiveSurface)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Netwerk", fontSize = 12.sp, color = ImmersiveTextSecondary)
                Text("$score/100", fontSize = 12.sp, color = scoreColor)
            }
            LinearProgressIndicator(
                progress = { score / 100f },
                modifier = Modifier.fillMaxWidth(),
                color = scoreColor,
                trackColor = ImmersiveTextSecondary.copy(alpha = 0.3f)
            )
            Text(label, fontSize = 13.sp, color = ImmersiveTextPrimary)
        }
    }
}
