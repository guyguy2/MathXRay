package com.happypuppy.mathx_ray.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.happypuppy.mathx_ray.R
import com.happypuppy.mathx_ray.domain.AdditionInstruction
import com.happypuppy.mathx_ray.domain.AdditionInstruction.Column.Place
import com.happypuppy.mathx_ray.domain.DigitRange
import com.happypuppy.mathx_ray.domain.LessonAction
import com.happypuppy.mathx_ray.domain.SubtractionInstruction

internal data class LessonCopy(val title: String, val explanation: String)

@Composable
internal fun SubtractionInstruction.localizedCopy(): LessonCopy = when (this) {
    is SubtractionInstruction.Start -> {
        val digits = topDigits
        val hundreds = pluralStringResource(R.plurals.lesson_count_hundreds, digits.hundreds, digits.hundreds)
        val tens = pluralStringResource(R.plurals.lesson_count_tens, digits.tens, digits.tens)
        val ones = pluralStringResource(R.plurals.lesson_count_ones, digits.ones, digits.ones)
        val explanation = when (range) {
            DigitRange.One -> stringResource(R.string.lesson_sub_start_one, ones)
            DigitRange.Two -> stringResource(R.string.lesson_sub_start_two, tens, ones)
            DigitRange.Three -> stringResource(R.string.lesson_sub_start_three, hundreds, tens, ones)
        }
        LessonCopy(stringResource(R.string.lesson_sub_start_title, top, bottom), explanation)
    }
    is SubtractionInstruction.NeedOnes -> LessonCopy(
        stringResource(R.string.lesson_sub_need_ones_title),
        stringResource(R.string.lesson_sub_need_ones, available, removed),
    )
    is SubtractionInstruction.NeedOnesAcrossZero -> LessonCopy(
        stringResource(R.string.lesson_sub_need_ones_zero_title),
        stringResource(R.string.lesson_sub_need_ones_zero, available, removed),
    )
    is SubtractionInstruction.TradeHundredsForOnes -> LessonCopy(
        stringResource(R.string.lesson_sub_trade_hundreds_for_ones_title),
        stringResource(R.string.lesson_sub_trade_hundreds_for_ones),
    )
    is SubtractionInstruction.SubtractOnes -> {
        if (regrouped) {
            val dots = pluralStringResource(R.plurals.lesson_count_dots, available, available)
            LessonCopy(
                stringResource(R.string.lesson_sub_trade_tens_title),
                stringResource(R.string.lesson_sub_trade_tens, dots, available, removed, remainder),
            )
        } else {
            val ones = pluralStringResource(R.plurals.lesson_count_ones_lower, available, available)
            LessonCopy(
                stringResource(R.string.lesson_sub_enough_ones_title),
                stringResource(R.string.lesson_sub_enough_ones, ones, available, removed, remainder),
            )
        }
    }
    is SubtractionInstruction.NeedTens -> {
        val tens = pluralStringResource(R.plurals.lesson_count_tens_lower, available, available)
        LessonCopy(
            stringResource(R.string.lesson_sub_need_tens_title),
            stringResource(R.string.lesson_sub_need_tens, tens, removed),
        )
    }
    is SubtractionInstruction.SubtractTens -> {
        if (regrouped) {
            val tens = pluralStringResource(R.plurals.lesson_count_tens_lower, available, available)
            LessonCopy(
                stringResource(R.string.lesson_sub_trade_hundreds_title),
                stringResource(R.string.lesson_sub_trade_hundreds, tens, available, removed, remainder),
            )
        } else {
            LessonCopy(
                stringResource(R.string.lesson_sub_enough_tens_title),
                stringResource(R.string.lesson_sub_enough_tens, available, removed, remainder),
            )
        }
    }
}

@Composable
internal fun AdditionInstruction.localizedCopy(): LessonCopy = when (this) {
    is AdditionInstruction.Start -> LessonCopy(
        stringResource(R.string.lesson_add_start_title, top, bottom),
        stringResource(R.string.lesson_add_start),
    )
    is AdditionInstruction.Column -> {
        val placeLabel = stringResource(
            when (place) {
                Place.Ones -> R.string.a11y_place_ones
                Place.Tens -> R.string.a11y_place_tens
                Place.Hundreds -> R.string.a11y_place_hundreds
            }
        )
        val title = if (carryIn > 0) {
            stringResource(R.string.lesson_add_column_with_carry_title, placeLabel, left, right, carryIn, total)
        } else {
            stringResource(R.string.lesson_add_column_title, placeLabel, left, right, total)
        }
        val explanation = if (carryOut > 0) {
            val resource = when (place) {
                Place.Ones -> R.string.lesson_add_carry_to_tens
                Place.Tens -> R.string.lesson_add_carry_to_hundreds
                Place.Hundreds -> R.string.lesson_add_carry_to_thousands
            }
            stringResource(resource, total, writtenDigit, carryOut)
        } else {
            val resource = when (place) {
                Place.Ones -> R.string.lesson_add_no_carry_ones
                Place.Tens -> R.string.lesson_add_no_carry_tens
                Place.Hundreds -> R.string.lesson_add_no_carry_hundreds
            }
            stringResource(resource, total)
        }
        LessonCopy(title, explanation)
    }
    is AdditionInstruction.Finish -> LessonCopy(
        stringResource(R.string.lesson_add_finish_title, top, bottom, sum),
        stringResource(R.string.lesson_add_finish, sum),
    )
}

@Composable
internal fun LessonAction.localizedLabel(): String = stringResource(
    when (this) {
        LessonAction.CheckOnes -> R.string.lesson_check_ones
        LessonAction.CheckTens -> R.string.lesson_check_tens
        LessonAction.CheckHundreds -> R.string.lesson_check_hundreds
        LessonAction.UngroupTens -> R.string.lesson_ungroup_tens
        LessonAction.UngroupHundreds -> R.string.lesson_ungroup_hundreds
        LessonAction.FinishSubtraction -> R.string.lesson_finish_subtraction
        LessonAction.FinishAddition -> R.string.lesson_finish_addition
        LessonAction.StartOver -> R.string.lesson_start_over
    }
)
