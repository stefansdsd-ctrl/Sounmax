package com.example.data

import android.content.Context
import kotlin.math.max
import kotlin.math.min

/**
 * Verbeterde battery ETA predictor.
 * Gebruikt BatteryHistory + volume level + codec type voor nauwkeurigere schatting.
 * ANC, spatial, software ANC factoren meegenomen.
 */
object SmartBatteryPredictor {
    fun improvedEtaHours(context: Context, currentLevel: Int, volumePercent: Int = 50, codec: String = "AAC"): Float {
        val base = BatteryHistory.etaHours(context, currentLevel)
        if (base < 0) return base // charging

        // Volume factor: higher volume drains faster
        val volFactor = 1f + (volumePercent - 50) * 0.008f // +0.4% per % above 50

        // Codec factor: LDAC uses more power
        val codecFactor = when {
            codec.contains("LDAC", ignoreCase = true) -> 1.15f
            codec.contains("aptX", ignoreCase = true) -> 1.08f
            codec.contains("LC3", ignoreCase = true) -> 1.05f
            else -> 1.0f
        }

        // Spatial / software ANC extra drain
        val prefs = context.getSharedPreferences("soundmax_wellness", Context.MODE_PRIVATE)
        val spatialOn = prefs.getBoolean("spatializer_on", false)
        val softAnc = prefs.getBoolean("software_anc_on", false)
        val extraFactor = 1f + (if (spatialOn) 0.1f else 0f) + (if (softAnc) 0.12f else 0f)

        val adjusted = base / (volFactor * codecFactor * extraFactor)
        return max(0.5f, min(60f, adjusted))
    }

    fun confidence(context: Context): String {
        val history = BatteryHistory.load(context)
        return when {
            history.size >= 20 -> "Hoog"
            history.size >= 8 -> "Medium"
            else -> "Laag (meer data nodig)"
        }
    }
}