package com.example.dsp

import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.pow

/**
 * Convert parametric EQ bands (freq/gain/Q) to 10-band graphic EQ gains.
 * Uses peaking filter response approximation at graphic band centers.
 * Useful for AutoEQ parametric imports or advanced user control.
 */
object ParametricEq {

    data class Band(val freq: Float, val gainDb: Float, val q: Float = 1.0f)

    private val graphicCenters = listOf(31f, 62f, 125f, 250f, 500f, 1000f, 2000f, 4000f, 8000f, 16000f)

    /**
     * Convert list of parametric bands to 10-band gains (dB).
     * @param bands parametric filters
     * @param strength 0..1 scale of the correction
     */
    fun toGraphic(bands: List<Band>, strength: Float = 1f): List<Float> {
        if (bands.isEmpty()) return List(10) { 0f }
        val s = strength.coerceIn(0f, 1f)
        return graphicCenters.map { center ->
            var totalGain = 0f
            for (b in bands) {
                totalGain += peakingResponse(center, b.freq, b.gainDb, b.q)
            }
            (totalGain * s).coerceIn(-12f, 12f)
        }
    }

    /** Approximate peaking filter magnitude response at targetFreq (simplified biquad). */
    private fun peakingResponse(targetFreq: Float, centerFreq: Float, gainDb: Float, q: Float): Float {
        if (gainDb == 0f || centerFreq <= 0f || targetFreq <= 0f) return 0f
        val w0 = 2 * Math.PI.toFloat() * centerFreq / 48000f // assume 48k sample rate
        val alpha = (kotlin.math.sin(w0) / (2 * q.coerceIn(0.1f, 10f)))
        val A = 10f.pow(gainDb / 40f)

        // Simplified magnitude at target (relative to center)
        val ratio = targetFreq / centerFreq
        val logRatio = ln(ratio.coerceAtLeast(0.01f))
        val bandwidth = 1f / q.coerceAtLeast(0.1f)
        val response = gainDb * exp(-(logRatio * logRatio) / (2 * bandwidth * bandwidth))
        return response
    }

    /** Sample Harman-like parametric for TAH6519 closed ANC. */
    fun sampleHarmanParametric(): List<Band> = listOf(
        Band(40f, 4.5f, 0.7f),
        Band(200f, -1.2f, 0.9f),
        Band(2500f, 3.5f, 1.2f),
        Band(8000f, 2.0f, 1.0f)
    )

    /** Create EqPreset from parametric. */
    fun toPreset(bands: List<Band>, name: String = "Parametric", strength: Float = 1f): EqPreset {
        val gains = toGraphic(bands, strength)
        return EqPreset(
            name = name,
            bandGains = gains,
            bassBoost = 400,
            virtualizer = 350,
            loudness = 450,
            clarity = 8.5f,
            isCustom = true,
            description = "Parametric → graphic (${bands.size} bands, strength ${(strength * 100).toInt()}%)"
        )
    }
}
