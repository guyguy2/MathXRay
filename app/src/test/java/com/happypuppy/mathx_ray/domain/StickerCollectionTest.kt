package com.happypuppy.mathx_ray.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StickerCollectionTest {

    @Test fun `first guided regroup across zero awards matching stickers once`() {
        val earned = evaluateNewStickers(
            currentUnlocked = emptySet(),
            newSolvedCount = 1,
            newQuizSolvedCount = 0,
            hadRegroup = true,
            hadAcrossZero = true,
            reachedThousand = false,
            wasQuiz = false,
        )

        assertEquals(
            setOf(MathSticker.FirstSpark, MathSticker.RegroupRookie, MathSticker.ZeroHero),
            earned,
        )

        // Repeating the same solve should not re-emit already unlocked stickers.
        val second = evaluateNewStickers(
            currentUnlocked = earned.map { it.id }.toSet(),
            newSolvedCount = 2,
            newQuizSolvedCount = 0,
            hadRegroup = true,
            hadAcrossZero = true,
            reachedThousand = false,
            wasQuiz = false,
        )
        assertTrue(second.isEmpty())
    }

    @Test fun `quiz milestones and thousand builder unlock on thresholds`() {
        val earned = evaluateNewStickers(
            currentUnlocked = setOf(MathSticker.FirstSpark.id),
            newSolvedCount = 10,
            newQuizSolvedCount = 5,
            hadRegroup = true,
            hadAcrossZero = false,
            reachedThousand = true,
            wasQuiz = true,
        )

        assertTrue(MathSticker.ThousandBuilder in earned)
        assertTrue(MathSticker.QuizStarter in earned)
        assertTrue(MathSticker.FiveStarSolver in earned)
        assertTrue(MathSticker.QuizChamp in earned)
        assertTrue(MathSticker.TenStarMaster in earned)
        assertTrue(MathSticker.FirstSpark !in earned)
    }
}
