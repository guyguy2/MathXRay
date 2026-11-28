package com.happypuppy.mathx_ray.audio

import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

internal const val SOUND_SAMPLE_RATE = 22_050

/**
 * Pure Kotlin classroom sound synthesizer producing warm, soft marimba/chime PCM waveforms
 * (16-bit signed mono at [SOUND_SAMPLE_RATE] Hz) with zero external audio assets.
 */
internal object ClassroomSoundSynth {

    private val pentatonicHz = doubleArrayOf(
        523.25, // C5
        587.33, // D5
        659.25, // E5
        783.99, // G5
        880.00, // A5
    )

    fun synthesizeStepPop(stepIndex: Int = 0): ShortArray {
        val freq = pentatonicHz[stepIndex.coerceAtLeast(0) % pentatonicHz.size]
        val samples = (SOUND_SAMPLE_RATE * 0.11).toInt()
        val buf = DoubleArray(samples)
        addMarimbaNote(buf, startSample = 0, durationSamples = samples, freqHz = freq, gain = 0.42)
        return toPcm16(buf)
    }

    fun synthesizeRegroupSparkle(): ShortArray {
        val total = (SOUND_SAMPLE_RATE * 0.24).toInt()
        val buf = DoubleArray(total)
        val noteLen = (SOUND_SAMPLE_RATE * 0.15).toInt()
        val offset = (SOUND_SAMPLE_RATE * 0.065).toInt()
        addMarimbaNote(buf, startSample = 0, durationSamples = noteLen, freqHz = 659.25, gain = 0.36) // E5
        addMarimbaNote(buf, startSample = offset, durationSamples = total - offset, freqHz = 880.00, gain = 0.40) // A5
        return toPcm16(buf)
    }

    fun synthesizeClampThud(): ShortArray {
        val samples = (SOUND_SAMPLE_RATE * 0.09).toInt()
        val buf = DoubleArray(samples)
        var phase = 0.0
        val attackSamples = (SOUND_SAMPLE_RATE * 0.003).toInt().coerceAtLeast(1)
        val releaseSamples = (SOUND_SAMPLE_RATE * 0.015).toInt().coerceAtLeast(1)
        for (i in 0 until samples) {
            val t = i.toDouble() / SOUND_SAMPLE_RATE
            val progress = i.toDouble() / samples
            val freq = 205.0 - 85.0 * progress
            phase += 2.0 * PI * freq / SOUND_SAMPLE_RATE
            val attack = if (i < attackSamples) i.toDouble() / attackSamples else 1.0
            val release = if (i > samples - releaseSamples) (samples - i).toDouble() / releaseSamples else 1.0
            val decay = exp(-t * 36.0)
            buf[i] = 0.45 * attack * release * decay * (sin(phase) + 0.25 * sin(phase * 1.9))
        }
        return toPcm16(buf)
    }

    fun synthesizeFinishFanfare(): ShortArray {
        val total = (SOUND_SAMPLE_RATE * 0.46).toInt()
        val buf = DoubleArray(total)
        val step = (SOUND_SAMPLE_RATE * 0.085).toInt()
        val noteDur = (SOUND_SAMPLE_RATE * 0.20).toInt()
        // Ascending C-major triad + C6 shimmer
        addMarimbaNote(buf, startSample = 0, durationSamples = noteDur, freqHz = 523.25, gain = 0.34) // C5
        addMarimbaNote(buf, startSample = step, durationSamples = noteDur, freqHz = 659.25, gain = 0.36) // E5
        addMarimbaNote(buf, startSample = step * 2, durationSamples = total - step * 2, freqHz = 783.99, gain = 0.38) // G5
        addMarimbaNote(buf, startSample = step * 3, durationSamples = total - step * 3, freqHz = 1046.50, gain = 0.30) // C6
        return toPcm16(buf)
    }

    private fun addMarimbaNote(
        out: DoubleArray,
        startSample: Int,
        durationSamples: Int,
        freqHz: Double,
        gain: Double,
    ) {
        val attackSamples = (SOUND_SAMPLE_RATE * 0.004).toInt().coerceAtLeast(1)
        val releaseSamples = (SOUND_SAMPLE_RATE * 0.018).toInt().coerceAtLeast(1)
        val end = (startSample + durationSamples).coerceAtMost(out.size)
        val len = end - startSample
        for (k in 0 until len) {
            val t = k.toDouble() / SOUND_SAMPLE_RATE
            val attack = if (k < attackSamples) k.toDouble() / attackSamples else 1.0
            val release = if (k > len - releaseSamples) (len - k).toDouble() / releaseSamples else 1.0
            val env = attack * release * exp(-t * 17.5)
            val strike = exp(-t * 65.0)
            val wave = sin(2.0 * PI * freqHz * t) +
                0.22 * sin(2.0 * PI * freqHz * 2.0 * t) * exp(-t * 25.0) +
                0.12 * sin(2.0 * PI * freqHz * 4.0 * t) * strike
            out[startSample + k] += gain * env * wave
        }
    }

    private fun toPcm16(samples: DoubleArray): ShortArray {
        val pcm = ShortArray(samples.size)
        for (i in samples.indices) {
            val clamped = samples[i].coerceIn(-0.98, 0.98)
            pcm[i] = (clamped * Short.MAX_VALUE).toInt().toShort()
        }
        return pcm
    }
}
