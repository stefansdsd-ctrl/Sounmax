package com.example.data

import kotlin.math.pow

/** Simple parametric EQ band: frequency, gain, Q. */
data class ParametricBand(
    val freqHz: Float,
    val gainDb: Float,
    val q: Float = 1f
)

object ParametricEq {
    /** Convert list of parametric bands to 10-band graphic EQ gains (approx). */
    fun toGraphic(bands: List<ParametricBand>, centerFreqs: List<Float> = listOf(31f, 62f, 125f, 250f, 500f, 1000f, 2000f, 4000f, 8000f, 16000f)): FloatArray {
        val gains = FloatArray(centerFreqs.size) { 0f }
        for (band in bands) {
            for (i in centerFreqs.indices) {
                val dist = Math.abs(Math.log(centerFreqs[i].toDouble() / band.freqHz) / Math.log(2.0)).toFloat()
                val influence = (1f / (1f + dist * band.q)).coerceIn(0f, 1f)
                gains[i] += band.gainDb * influence
            }
        }
        return gains.map { it.coerceIn(-12f, 12f) }.toFloatArray()
    }

    fun sampleHarman(): List<ParametricBand> = listOf(
        ParametricBand(80f, 3f, 0.7f),
        ParametricBand(200f, -1.5f, 1f),
        ParametricBand(3000f, 2f, 1.2f),
        ParametricBand(8000f, 1.5f, 0.8f)
    )
}
