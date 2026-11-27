package com.happypuppy.mathx_ray.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LessonSummaryTest {

    @Test
    fun subtractionSummarizesOnlyChangesAndResultsVisibleAtEachStage() {
        val start = subtractionDisplayState(423, 156, Stage.Start).numericalSummary(Stage.Start)
        assertEquals(emptyList<DigitChange>(), start.changes)
        assertEquals(emptyList<PlaceCalculation>(), start.columns)
        assertNull(start.result)

        val ones = subtractionDisplayState(423, 156, Stage.SubtractOnes).numericalSummary(Stage.SubtractOnes)
        assertEquals(listOf(DigitChange(MathPlace.Tens, 2, 1), DigitChange(MathPlace.Ones, 3, 13)), ones.changes)
        assertEquals(listOf(PlaceCalculation(MathPlace.Ones, 13, 6, 7)), ones.columns)
        assertNull(ones.result)

        val finish = subtractionDisplayState(423, 156, Stage.Finish).numericalSummary(Stage.Finish)
        assertEquals(
            listOf(DigitChange(MathPlace.Hundreds, 4, 3), DigitChange(MathPlace.Tens, 1, 11)),
            finish.changes.takeLast(2),
        )
        assertEquals(
            listOf(
                PlaceCalculation(MathPlace.Ones, 13, 6, 7),
                PlaceCalculation(MathPlace.Tens, 11, 5, 6),
                PlaceCalculation(MathPlace.Hundreds, 3, 1, 2),
            ),
            finish.columns,
        )
        assertEquals(267, finish.result)
    }

    @Test
    fun subtractionDrawingDescribesTradesSeparatelyFromPiecesTakenAway() {
        val ones = subtractionDisplayState(423, 156, Stage.SubtractOnes)
            .drawingSummary(Stage.SubtractOnes, DigitRange.Three)
        assertEquals(
            listOf(
                ProofPlace(MathPlace.Hundreds, 4),
                ProofPlace(MathPlace.Tens, 2, tradedOut = 1),
                ProofPlace(MathPlace.Ones, 3, regroupedIn = 10, crossedOut = 6),
            ),
            ones.places,
        )

        val finish = subtractionDisplayState(423, 156, Stage.Finish)
            .drawingSummary(Stage.Finish, DigitRange.Three)
        assertEquals(
            listOf(
                ProofPlace(MathPlace.Hundreds, 4, tradedOut = 1, crossedOut = 1),
                ProofPlace(MathPlace.Tens, 2, regroupedIn = 10, tradedOut = 1, crossedOut = 5),
                ProofPlace(MathPlace.Ones, 3, regroupedIn = 10, crossedOut = 6),
            ),
            finish.places,
        )
    }

    @Test
    fun subtractionAcrossZeroSummarizesHundredsTradeThenTensTradeWithoutNegatives() {
        val hundredTrade = subtractionDisplayState(403, 156, Stage.UngroupHundredsForOnes)
        val hundredNumerical = hundredTrade.numericalSummary(Stage.UngroupHundredsForOnes)
        assertEquals(
            listOf(DigitChange(MathPlace.Hundreds, 4, 3), DigitChange(MathPlace.Tens, 0, 10)),
            hundredNumerical.changes,
        )
        assertEquals(emptyList<PlaceCalculation>(), hundredNumerical.columns)
        assertNull(hundredNumerical.result)
        assertEquals(
            listOf(
                ProofPlace(MathPlace.Hundreds, 4, tradedOut = 1),
                ProofPlace(MathPlace.Tens, 0, regroupedIn = 10),
                ProofPlace(MathPlace.Ones, 3),
            ),
            hundredTrade.drawingSummary(Stage.UngroupHundredsForOnes, DigitRange.Three).places,
        )

        val finish = subtractionDisplayState(403, 156, Stage.Finish)
        val finishNumerical = finish.numericalSummary(Stage.Finish)
        assertEquals(
            listOf(
                DigitChange(MathPlace.Hundreds, 4, 3),
                DigitChange(MathPlace.Tens, 0, 10),
                DigitChange(MathPlace.Tens, 10, 9),
                DigitChange(MathPlace.Ones, 3, 13),
            ),
            finishNumerical.changes,
        )
        assertEquals(
            listOf(
                PlaceCalculation(MathPlace.Ones, 13, 6, 7),
                PlaceCalculation(MathPlace.Tens, 9, 5, 4),
                PlaceCalculation(MathPlace.Hundreds, 3, 1, 2),
            ),
            finishNumerical.columns,
        )
        assertEquals(247, finishNumerical.result)
        assertEquals(
            listOf(
                ProofPlace(MathPlace.Hundreds, 4, tradedOut = 1, crossedOut = 1),
                ProofPlace(MathPlace.Tens, 0, regroupedIn = 10, tradedOut = 1, crossedOut = 5),
                ProofPlace(MathPlace.Ones, 3, regroupedIn = 10, crossedOut = 6),
            ),
            finish.drawingSummary(Stage.Finish, DigitRange.Three).places,
        )
    }

    @Test
    fun subtractionWithNoRegroupingDoesNotInventChangesOrHiddenPlaces() {
        val state = subtractionDisplayState(8, 8, Stage.Finish)
        val numerical = state.numericalSummary(Stage.Finish)
        assertEquals(emptyList<DigitChange>(), numerical.changes)
        assertEquals(listOf(PlaceCalculation(MathPlace.Ones, 8, 8, 0)), numerical.columns)
        assertEquals(0, numerical.result)
        assertEquals(listOf(ProofPlace(MathPlace.Ones, 8, crossedOut = 8)), state.drawingSummary(Stage.Finish, DigitRange.One).places)
    }

    @Test
    fun additionDoesNotRevealCarryOrResultsBeforeTheyAppear() {
        val start = additionDisplayState(956, 378, AdditionStage.Start).numericalSummary()
        assertEquals(emptyList<PlaceCalculation>(), start.columns)
        assertNull(start.result)

        val tens = additionDisplayState(956, 378, AdditionStage.AddTens).numericalSummary()
        assertEquals(
            listOf(PlaceCalculation(MathPlace.Ones, 6, 8, 14, carryOut = 1), PlaceCalculation(MathPlace.Tens, 5, 7, 13, carryIn = 1, carryOut = 1)),
            tens.columns,
        )
        assertNull(tens.result)

        val hundreds = additionDisplayState(956, 378, AdditionStage.AddHundreds).numericalSummary()
        assertEquals(PlaceCalculation(MathPlace.Hundreds, 9, 3, 13, carryIn = 1, carryOut = 1), hundreds.columns.last())
        assertEquals(1334, hundreds.result)
    }

    @Test
    fun additionDrawingIncludesNewPlacesWhenCarryingBeyondThePracticeRange() {
        val start = additionDisplayState(8, 6, AdditionStage.Start).drawingSummary(DigitRange.One)
        assertEquals(listOf(ProofPlace(MathPlace.Ones, 14)), start.places)

        val carried = additionDisplayState(8, 6, AdditionStage.AddOnes).drawingSummary(DigitRange.One)
        assertEquals(listOf(ProofPlace(MathPlace.Tens, 0, regroupedIn = 1), ProofPlace(MathPlace.Ones, 14)), carried.places)

        val thousands = additionDisplayState(956, 378, AdditionStage.Finish).drawingSummary(DigitRange.Three)
        assertEquals(
            listOf(
                ProofPlace(MathPlace.Thousands, 0, regroupedIn = 1),
                ProofPlace(MathPlace.Hundreds, 12, regroupedIn = 1),
                ProofPlace(MathPlace.Tens, 12, regroupedIn = 1),
                ProofPlace(MathPlace.Ones, 14),
            ),
            thousands.places,
        )
    }
}
