package com.proaudiorack.dsp

import kotlin.math.*

/**
 * Sample-based stereo DSP core. Call process() with interleaved Float PCM in [-1, 1].
 * This is an application DSP engine, not a system-wide Android audio hook.
 */
class RackDsp(sampleRate: Float = 48000f) {
    var enabled = true
    var subharmonicMix = 0.35f
    var bassContour = 0.30f
    var highProcess = 0.20f
    var outputGain = 1f
    var limiterCeiling = 0.94f
    private val sr = sampleRate
    private var phase = 0.0
    private var previousMono = 0f
    private var envelope = 0f
    private var lpStateL = 0f
    private var lpStateR = 0f
    private var hpStateL = 0f
    private var hpStateR = 0f

    fun process(interleaved: FloatArray) {
        if (!enabled) return
        val alpha = 1f - exp((-2.0 * PI * 55.0 / sr)).toFloat()
        val hpAlpha = (exp((-2.0 * PI * 28.0 / sr))).toFloat()
        var i = 0
        while (i + 1 < interleaved.size) {
            var l = interleaved[i]
            var r = interleaved[i + 1]
            val mono = (l + r) * 0.5f
            lpStateL += alpha * (l - lpStateL)
            lpStateR += alpha * (r - lpStateR)
            val low = (lpStateL + lpStateR) * 0.5f
            val transient = abs(mono - previousMono)
            envelope = max(transient, envelope * 0.992f)
            previousMono = mono

            // Rectification-based octave-down synthesis, gated by low-frequency energy.
            phase += (2.0 * PI * 42.0 / sr)
            if (phase >= 2.0 * PI) phase -= 2.0 * PI
            val subOsc = sin(phase).toFloat()
            val lowGate = (abs(low) * 3.0f).coerceIn(0f, 1f)
            val synthesized = subOsc * lowGate * subharmonicMix * 0.22f

            l += low * bassContour * 0.55f + synthesized
            r += low * bassContour * 0.55f + synthesized

            // Gentle high-band contour; intentionally conservative to reduce fatigue.
            val highL = l - lpStateL
            val highR = r - lpStateR
            l += highL * highProcess * 0.12f
            r += highR * highProcess * 0.12f

            l *= outputGain
            r *= outputGain
            l = softLimit(l, limiterCeiling)
            r = softLimit(r, limiterCeiling)

            // 28 Hz one-pole subsonic protection.
            hpStateL = hpAlpha * (hpStateL + l - interleaved[i])
            hpStateR = hpAlpha * (hpStateR + r - interleaved[i + 1])
            interleaved[i] = hpStateL
            interleaved[i + 1] = hpStateR
            i += 2
        }
    }

    private fun softLimit(x: Float, ceiling: Float): Float {
        val c = ceiling.coerceIn(0.5f, 0.999f)
        return (tanh((x / c).toDouble()).toFloat() * c / tanh(1.0).toFloat()).coerceIn(-c, c)
    }
}
