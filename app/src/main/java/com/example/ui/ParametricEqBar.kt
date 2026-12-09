package com.example.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ParametricEq
import com.example.data.ParametricBand
import com.example.dsp.EqPreset
import com.example.ui.theme.ImmersiveTextSecondary

/**
 * Parametric EQ bar: apply Harman sample or adjust strength, visualize curve.
 */
@Composable
fun ParametricEqBar(viewModel: MainViewModel) {
    val context = LocalContext.current
    var strength by remember { mutableStateOf(1f) }
    var currentGains by remember { mutableStateOf(listOf(0f,0f,0f,0f,0f,0f,0f,0f,0f,0f)) }

    fun applyHarman() {
        val bands = ParametricEq.sampleHarman().map { it.copy(gainDb = it.gainDb * strength) }
        val graphic = ParametricEq.toGraphic(bands).toList()
        currentGains = graphic
        val preset = EqPreset(
            name = "Parametric Harman",
            bandGains = graphic,
            isCustom = true,
            category = "Parametric",
            description = "Harman curve via parametric, strength ${(strength*100).toInt()}%"
        )
        viewModel.applyPreset(preset)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text("Parametric EQ", fontSize = 12.sp, color = ImmersiveTextSecondary)
        EqCurveVisualizer(gains = currentGains)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Sterkte ${(strength * 100).toInt()}%", fontSize = 11.sp, color = ImmersiveTextSecondary)
            Slider(
                value = strength,
                onValueChange = { strength = it; applyHarman() },
                valueRange = 0.2f..1.5f,
                modifier = Modifier.weight(1f)
            )
        }
        Button(onClick = { applyHarman() }) {
            Text("Apply Harman")
        }
    }
}
