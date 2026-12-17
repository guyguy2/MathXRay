package com.happypuppy.mathx_ray.domain

import com.happypuppy.mathx_ray.audio.ClassroomSoundSynth
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MathXRayCommonSmokeTest {
    @Test
    fun subtractionAndAdditionModelsSolveDeterministically() {
        val sub = generateSteps(423, 156)
        assertTrue(sub.isNotEmpty())
        assertEquals(Stage.Finish, sub.last().stage)

        val add = generateAdditionSteps(256, 378)
        assertTrue(add.isNotEmpty())
        assertEquals(AdditionStage.Finish, add.last().stage)
    }

    @Test
    fun synthGeneratesNonEmptyPcmForAllSoundPacks() {
        for (pack in SoundPack.entries) {
            assertTrue(ClassroomSoundSynth.synthesizePackPreview(pack).isNotEmpty())
            assertTrue(ClassroomSoundSynth.synthesizeFinishFanfare(pack).isNotEmpty())
        }
        assertTrue(ClassroomSoundSynth.synthesizeClampThud().isNotEmpty())
    }

    @Test
    fun parentGateProducesValidChallenge() {
        val challenge = generateParentGateChallenge()
        assertEquals(challenge.left * challenge.right, challenge.answer)
        assertTrue(challenge.answer in challenge.choices)
    }
}
