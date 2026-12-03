package com.happypuppy.mathx_ray.audio

import com.happypuppy.mathx_ray.domain.MathPlace
import com.happypuppy.mathx_ray.domain.SoundPack
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

internal const val SOUND_SAMPLE_RATE = 22_050

/**
 * Pure Kotlin classroom sound synthesizer producing 16-bit signed mono PCM waveforms
 * at [SOUND_SAMPLE_RATE] Hz across three distinct [SoundPack] timbres with zero audio asset bloat.
 */
internal object ClassroomSoundSynth {

    private val pentatonicHz = doubleArrayOf(
        523.25, // C5
        587.33, // D5
        659.25, // E5
        783.99, // G5
        880.00, // A5
    )

    fun synthesizeStepPop(stepIndex: Int = 0, pack: SoundPack = SoundPack.Marimba): ShortArray {
        val freq = pentatonicHz[stepIndex.coerceAtLeast(0) % pentatonicHz.size]
        val samples = (SOUND_SAMPLE_RATE * 0.11).toInt()
        val buf = DoubleArray(samples)
        when (pack) {
            SoundPack.Marimba -> addMarimbaNote(buf, 0, samples, freq, gain = 0.42)
            SoundPack.Arcade -> addChiptuneNote(buf, 0, samples, freq, gain = 0.36)
            SoundPack.ToyPop -> addBubblePop(buf, 0, samples, freq * 0.85, freq * 1.35, gain = 0.44)
        }
        return toPcm16(buf)
    }

    fun synthesizeBlockTap(place: MathPlace, pack: SoundPack = SoundPack.Marimba): ShortArray {
        val baseFreq = when (place) {
            MathPlace.Thousands -> 261.63 // C4
            MathPlace.Hundreds -> 329.63  // E4
            MathPlace.Tens -> 493.88      // B4
            MathPlace.Ones -> 783.99      // G5
        }
        val samples = (SOUND_SAMPLE_RATE * 0.085).toInt()
        val buf = DoubleArray(samples)
        when (pack) {
            SoundPack.Marimba -> addMarimbaNote(buf, 0, samples, baseFreq, gain = 0.44)
            SoundPack.Arcade -> addChiptuneNote(buf, 0, samples, baseFreq * 1.25, gain = 0.36)
            SoundPack.ToyPop -> addBubblePop(buf, 0, samples, baseFreq * 0.9, baseFreq * 1.45, gain = 0.44)
        }
        return toPcm16(buf)
    }

    fun synthesizeRegroupSparkle(pack: SoundPack = SoundPack.Marimba): ShortArray {
        val total = (SOUND_SAMPLE_RATE * 0.24).toInt()
        val buf = DoubleArray(total)
        val noteLen = (SOUND_SAMPLE_RATE * 0.15).toInt()
        val offset = (SOUND_SAMPLE_RATE * 0.065).toInt()
        when (pack) {
            SoundPack.Marimba -> {
                addMarimbaNote(buf, 0, noteLen, 659.25, gain = 0.36)
                addMarimbaNote(buf, offset, total - offset, 880.00, gain = 0.40)
            }
            SoundPack.Arcade -> {
                val step = (SOUND_SAMPLE_RATE * 0.055).toInt()
                addChiptuneNote(buf, 0, step + 400, 523.25, gain = 0.32)
                addChiptuneNote(buf, step, step + 400, 659.25, gain = 0.34)
                addChiptuneNote(buf, step * 2, total - step * 2, 1046.50, gain = 0.36)
            }
            SoundPack.ToyPop -> {
                addBubblePop(buf, 0, noteLen, 440.0, 740.0, gain = 0.40)
                addBubblePop(buf, offset, total - offset, 660.0, 1120.0, gain = 0.42)
            }
        }
        return toPcm16(buf)
    }

    fun synthesizeCarrySnap(pack: SoundPack = SoundPack.Marimba): ShortArray {
        val total = (SOUND_SAMPLE_RATE * 0.22).toInt()
        val buf = DoubleArray(total)
        val step = (SOUND_SAMPLE_RATE * 0.06).toInt()
        when (pack) {
            SoundPack.Marimba -> {
                addMarimbaNote(buf, 0, (SOUND_SAMPLE_RATE * 0.12).toInt(), 587.33, gain = 0.35)
                addMarimbaNote(buf, step, total - step, 880.00, gain = 0.42)
            }
            SoundPack.Arcade -> {
                addChiptuneNote(buf, 0, step + 300, 587.33, gain = 0.34)
                addChiptuneNote(buf, step, total - step, 880.00, gain = 0.38)
            }
            SoundPack.ToyPop -> {
                addBubblePop(buf, 0, (SOUND_SAMPLE_RATE * 0.10).toInt(), 500.0, 760.0, gain = 0.38)
                addBubblePop(buf, step, total - step, 760.0, 1046.5, gain = 0.42)
            }
        }
        return toPcm16(buf)
    }

    fun synthesizeQuizCorrect(pack: SoundPack = SoundPack.Marimba): ShortArray {
        val total = (SOUND_SAMPLE_RATE * 0.25).toInt()
        val buf = DoubleArray(total)
        val step = (SOUND_SAMPLE_RATE * 0.075).toInt()
        when (pack) {
            SoundPack.Marimba -> {
                addMarimbaNote(buf, 0, (SOUND_SAMPLE_RATE * 0.14).toInt(), 659.25, gain = 0.38)
                addMarimbaNote(buf, step, total - step, 987.77, gain = 0.42)
            }
            SoundPack.Arcade -> {
                addChiptuneNote(buf, 0, step + 300, 659.25, gain = 0.35)
                addChiptuneNote(buf, step, total - step, 987.77, gain = 0.38)
            }
            SoundPack.ToyPop -> {
                addBubblePop(buf, 0, (SOUND_SAMPLE_RATE * 0.12).toInt(), 587.33, 880.0, gain = 0.40)
                addBubblePop(buf, step, total - step, 783.99, 1174.66, gain = 0.44)
            }
        }
        return toPcm16(buf)
    }

    fun synthesizeQuizHint(pack: SoundPack = SoundPack.Marimba): ShortArray {
        val total = (SOUND_SAMPLE_RATE * 0.20).toInt()
        val buf = DoubleArray(total)
        val step = (SOUND_SAMPLE_RATE * 0.08).toInt()
        when (pack) {
            SoundPack.Marimba -> {
                addMarimbaNote(buf, 0, (SOUND_SAMPLE_RATE * 0.10).toInt(), 392.00, gain = 0.34)
                addMarimbaNote(buf, step, total - step, 349.23, gain = 0.34)
            }
            SoundPack.Arcade -> {
                addChiptuneNote(buf, 0, step + 200, 392.00, gain = 0.30)
                addChiptuneNote(buf, step, total - step, 329.63, gain = 0.30)
            }
            SoundPack.ToyPop -> {
                addBubblePop(buf, 0, (SOUND_SAMPLE_RATE * 0.10).toInt(), 420.0, 340.0, gain = 0.36)
                addBubblePop(buf, step, total - step, 360.0, 290.0, gain = 0.36)
            }
        }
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

    fun synthesizeFinishFanfare(pack: SoundPack = SoundPack.Marimba): ShortArray {
        val total = (SOUND_SAMPLE_RATE * 0.46).toInt()
        val buf = DoubleArray(total)
        val step = (SOUND_SAMPLE_RATE * 0.085).toInt()
        val noteDur = (SOUND_SAMPLE_RATE * 0.20).toInt()
        when (pack) {
            SoundPack.Marimba -> {
                addMarimbaNote(buf, 0, noteDur, 523.25, gain = 0.34)
                addMarimbaNote(buf, step, noteDur, 659.25, gain = 0.36)
                addMarimbaNote(buf, step * 2, total - step * 2, 783.99, gain = 0.38)
                addMarimbaNote(buf, step * 3, total - step * 3, 1046.50, gain = 0.30)
            }
            SoundPack.Arcade -> {
                val arpDur = (SOUND_SAMPLE_RATE * 0.11).toInt()
                addChiptuneNote(buf, 0, arpDur, 523.25, gain = 0.30)
                addChiptuneNote(buf, step, arpDur, 659.25, gain = 0.32)
                addChiptuneNote(buf, step * 2, arpDur, 783.99, gain = 0.34)
                addChiptuneNote(buf, step * 3, total - step * 3, 1046.50, gain = 0.36)
            }
            SoundPack.ToyPop -> {
                addBubblePop(buf, 0, noteDur, 480.0, 580.0, gain = 0.32)
                addBubblePop(buf, step, noteDur, 600.0, 740.0, gain = 0.34)
                addBubblePop(buf, step * 2, total - step * 2, 740.0, 920.0, gain = 0.36)
                addBubblePop(buf, step * 3, total - step * 3, 960.0, 1280.0, gain = 0.36)
            }
        }
        return toPcm16(buf)
    }

    fun synthesizePackPreview(pack: SoundPack): ShortArray = synthesizeRegroupSparkle(pack)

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

    private fun addChiptuneNote(
        out: DoubleArray,
        startSample: Int,
        durationSamples: Int,
        freqHz: Double,
        gain: Double,
    ) {
        val attackSamples = (SOUND_SAMPLE_RATE * 0.003).toInt().coerceAtLeast(1)
        val releaseSamples = (SOUND_SAMPLE_RATE * 0.018).toInt().coerceAtLeast(1)
        val end = (startSample + durationSamples).coerceAtMost(out.size)
        val len = end - startSample
        for (k in 0 until len) {
            val t = k.toDouble() / SOUND_SAMPLE_RATE
            val attack = if (k < attackSamples) k.toDouble() / attackSamples else 1.0
            val release = if (k > len - releaseSamples) (len - k).toDouble() / releaseSamples else 1.0
            val env = attack * release * exp(-t * 12.0)
            // Softened retro pulse-like harmonic blend (odd harmonics 1, 3, 5)
            val wave = sin(2.0 * PI * freqHz * t) +
                0.33 * sin(2.0 * PI * freqHz * 3.0 * t) +
                0.16 * sin(2.0 * PI * freqHz * 5.0 * t)
            out[startSample + k] += gain * env * wave * 0.85
        }
    }

    private fun addBubblePop(
        out: DoubleArray,
        startSample: Int,
        durationSamples: Int,
        startFreqHz: Double,
        endFreqHz: Double,
        gain: Double,
    ) {
        val attackSamples = (SOUND_SAMPLE_RATE * 0.004).toInt().coerceAtLeast(1)
        val releaseSamples = (SOUND_SAMPLE_RATE * 0.018).toInt().coerceAtLeast(1)
        val end = (startSample + durationSamples).coerceAtMost(out.size)
        val len = end - startSample
        var phase = 0.0
        for (k in 0 until len) {
            val progress = if (len > 1) k.toDouble() / (len - 1) else 1.0
            val freq = startFreqHz + (endFreqHz - startFreqHz) * progress
            phase += 2.0 * PI * freq / SOUND_SAMPLE_RATE
            val t = k.toDouble() / SOUND_SAMPLE_RATE
            val attack = if (k < attackSamples) k.toDouble() / attackSamples else 1.0
            val release = if (k > len - releaseSamples) (len - k).toDouble() / releaseSamples else 1.0
            val env = attack * release * exp(-t * 19.0)
            out[startSample + k] += gain * env * sin(phase)
        }
    }

    private fun toPcm16(samples: DoubleArray): ShortArray {
        val pcm = ShortArray(samples.size)
        for (i in samples.indices) {
            val clamped = samples[i].coerceIn(-0.96, 0.96)
            pcm[i] = (clamped * Short.MAX_VALUE).toInt().toShort()
        }
        return pcm
    }
}
