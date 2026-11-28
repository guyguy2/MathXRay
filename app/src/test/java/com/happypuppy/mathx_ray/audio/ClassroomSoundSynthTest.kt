package com.happypuppy.mathx_ray.audio

import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class ClassroomSoundSynthTest {

    private fun assertCleanWaveform(name: String, pcm: ShortArray, minMs: Int, maxMs: Int) {
        val durationMs = pcm.size * 1000 / SOUND_SAMPLE_RATE
        assertTrue("$name duration ${durationMs}ms out of $minMs..$maxMs", durationMs in minMs..maxMs)
        val peak = pcm.maxOf { abs(it.toInt()) }
        assertTrue("$name peak $peak is too quiet", peak > 5_000)
        assertTrue("$name peak $peak clipped Short.MAX_VALUE", peak < Short.MAX_VALUE)
        assertTrue("$name start sample ${pcm.first()} should be near zero", abs(pcm.first().toInt()) < 500)
        assertTrue("$name end sample ${pcm.last()} should fade near zero", abs(pcm.last().toInt()) < 1_000)
    }

    @Test fun `step pops are clean and pitch-safe across step indices`() {
        for (i in 0..7) {
            assertCleanWaveform("stepPop($i)", ClassroomSoundSynth.synthesizeStepPop(i), 80, 150)
        }
    }

    @Test fun `regroup sparkle waveform is clean and bounded`() {
        assertCleanWaveform("regroupSparkle", ClassroomSoundSynth.synthesizeRegroupSparkle(), 180, 300)
    }

    @Test fun `clamp thud waveform is clean and bounded`() {
        assertCleanWaveform("clampThud", ClassroomSoundSynth.synthesizeClampThud(), 60, 130)
    }

    @Test fun `finish fanfare waveform is clean and bounded`() {
        assertCleanWaveform("finishFanfare", ClassroomSoundSynth.synthesizeFinishFanfare(), 350, 550)
    }
}
