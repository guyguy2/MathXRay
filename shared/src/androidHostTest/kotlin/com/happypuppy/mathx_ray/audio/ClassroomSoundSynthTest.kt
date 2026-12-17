package com.happypuppy.mathx_ray.audio

import com.happypuppy.mathx_ray.domain.MathPlace
import com.happypuppy.mathx_ray.domain.SoundPack
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class ClassroomSoundSynthTest {

    private fun assertCleanWaveform(name: String, pcm: ShortArray, minMs: Int, maxMs: Int) {
        val durationMs = pcm.size * 1000 / SOUND_SAMPLE_RATE
        assertTrue("$name duration ${durationMs}ms out of $minMs..$maxMs", durationMs in minMs..maxMs)
        val peak = pcm.maxOf { abs(it.toInt()) }
        assertTrue("$name peak $peak is too quiet", peak > 4_000)
        assertTrue("$name peak $peak clipped Short.MAX_VALUE", peak < Short.MAX_VALUE)
        assertTrue("$name start sample ${pcm.first()} should be near zero", abs(pcm.first().toInt()) < 500)
        assertTrue("$name end sample ${pcm.last()} should fade near zero", abs(pcm.last().toInt()) < 1_000)
    }

    @Test fun `step pops are clean and pitch-safe across all packs`() {
        for (pack in SoundPack.entries) {
            for (i in 0..7) {
                assertCleanWaveform("$pack stepPop($i)", ClassroomSoundSynth.synthesizeStepPop(i, pack), 80, 150)
            }
        }
    }

    @Test fun `block taps are clean across all places and packs`() {
        for (pack in SoundPack.entries) {
            for (place in MathPlace.entries) {
                assertCleanWaveform("$pack blockTap($place)", ClassroomSoundSynth.synthesizeBlockTap(place, pack), 60, 120)
            }
        }
    }

    @Test fun `regroup, carry, and quiz waveforms are clean across all packs`() {
        for (pack in SoundPack.entries) {
            assertCleanWaveform("$pack regroupSparkle", ClassroomSoundSynth.synthesizeRegroupSparkle(pack), 180, 300)
            assertCleanWaveform("$pack carrySnap", ClassroomSoundSynth.synthesizeCarrySnap(pack), 180, 270)
            assertCleanWaveform("$pack quizCorrect", ClassroomSoundSynth.synthesizeQuizCorrect(pack), 200, 300)
            assertCleanWaveform("$pack quizHint", ClassroomSoundSynth.synthesizeQuizHint(pack), 160, 260)
            assertCleanWaveform("$pack preview", ClassroomSoundSynth.synthesizePackPreview(pack), 180, 300)
        }
    }

    @Test fun `clamp thud waveform is clean and bounded`() {
        assertCleanWaveform("clampThud", ClassroomSoundSynth.synthesizeClampThud(), 60, 130)
    }

    @Test fun `finish fanfare waveform is clean across all packs`() {
        for (pack in SoundPack.entries) {
            assertCleanWaveform("$pack finishFanfare", ClassroomSoundSynth.synthesizeFinishFanfare(pack), 350, 550)
        }
    }
}
