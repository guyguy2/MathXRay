package com.happypuppy.mathx_ray.ui.components

import com.happypuppy.mathx_ray.resources.Res
import com.happypuppy.mathx_ray.resources.a11y_place_hundreds
import com.happypuppy.mathx_ray.resources.a11y_place_ones
import com.happypuppy.mathx_ray.resources.a11y_place_tens
import com.happypuppy.mathx_ray.resources.lesson_add_carry_to_hundreds
import com.happypuppy.mathx_ray.resources.lesson_add_carry_to_tens
import com.happypuppy.mathx_ray.resources.lesson_add_carry_to_thousands
import com.happypuppy.mathx_ray.resources.lesson_add_column_title
import com.happypuppy.mathx_ray.resources.lesson_add_column_with_carry_title
import com.happypuppy.mathx_ray.resources.lesson_add_finish
import com.happypuppy.mathx_ray.resources.lesson_add_finish_title
import com.happypuppy.mathx_ray.resources.lesson_add_no_carry_hundreds
import com.happypuppy.mathx_ray.resources.lesson_add_no_carry_ones
import com.happypuppy.mathx_ray.resources.lesson_add_no_carry_tens
import com.happypuppy.mathx_ray.resources.lesson_add_start
import com.happypuppy.mathx_ray.resources.lesson_add_start_title
import com.happypuppy.mathx_ray.resources.lesson_check_hundreds
import com.happypuppy.mathx_ray.resources.lesson_check_ones
import com.happypuppy.mathx_ray.resources.lesson_check_tens
import com.happypuppy.mathx_ray.resources.lesson_finish_addition
import com.happypuppy.mathx_ray.resources.lesson_finish_subtraction
import com.happypuppy.mathx_ray.resources.lesson_start_over
import com.happypuppy.mathx_ray.resources.lesson_sub_enough_ones
import com.happypuppy.mathx_ray.resources.lesson_sub_enough_ones_title
import com.happypuppy.mathx_ray.resources.lesson_sub_enough_tens
import com.happypuppy.mathx_ray.resources.lesson_sub_enough_tens_title
import com.happypuppy.mathx_ray.resources.lesson_sub_need_ones
import com.happypuppy.mathx_ray.resources.lesson_sub_need_ones_title
import com.happypuppy.mathx_ray.resources.lesson_sub_need_ones_zero
import com.happypuppy.mathx_ray.resources.lesson_sub_need_ones_zero_title
import com.happypuppy.mathx_ray.resources.lesson_sub_need_tens
import com.happypuppy.mathx_ray.resources.lesson_sub_need_tens_title
import com.happypuppy.mathx_ray.resources.lesson_sub_start_one
import com.happypuppy.mathx_ray.resources.lesson_sub_start_three
import com.happypuppy.mathx_ray.resources.lesson_sub_start_title
import com.happypuppy.mathx_ray.resources.lesson_sub_start_two
import com.happypuppy.mathx_ray.resources.lesson_sub_trade_hundreds
import com.happypuppy.mathx_ray.resources.lesson_sub_trade_hundreds_for_ones
import com.happypuppy.mathx_ray.resources.lesson_sub_trade_hundreds_for_ones_title
import com.happypuppy.mathx_ray.resources.lesson_sub_trade_hundreds_title
import com.happypuppy.mathx_ray.resources.lesson_sub_trade_tens
import com.happypuppy.mathx_ray.resources.lesson_sub_trade_tens_title
import com.happypuppy.mathx_ray.resources.lesson_ungroup_hundreds
import com.happypuppy.mathx_ray.resources.lesson_ungroup_tens
import com.happypuppy.mathx_ray.resources.lesson_count_dots
import com.happypuppy.mathx_ray.resources.lesson_count_hundreds
import com.happypuppy.mathx_ray.resources.lesson_count_ones
import com.happypuppy.mathx_ray.resources.lesson_count_ones_lower
import com.happypuppy.mathx_ray.resources.lesson_count_tens
import com.happypuppy.mathx_ray.resources.lesson_count_tens_lower

import androidx.compose.runtime.Composable
import org.jetbrains.compose.resources.pluralStringResource
import org.jetbrains.compose.resources.stringResource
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
        val hundreds = pluralStringResource(Res.plurals.lesson_count_hundreds, digits.hundreds, digits.hundreds)
        val tens = pluralStringResource(Res.plurals.lesson_count_tens, digits.tens, digits.tens)
        val ones = pluralStringResource(Res.plurals.lesson_count_ones, digits.ones, digits.ones)
        val explanation = when (range) {
            DigitRange.One -> stringResource(Res.string.lesson_sub_start_one, ones)
            DigitRange.Two -> stringResource(Res.string.lesson_sub_start_two, tens, ones)
            DigitRange.Three -> stringResource(Res.string.lesson_sub_start_three, hundreds, tens, ones)
        }
        LessonCopy(stringResource(Res.string.lesson_sub_start_title, top, bottom), explanation)
    }
    is SubtractionInstruction.NeedOnes -> LessonCopy(
        stringResource(Res.string.lesson_sub_need_ones_title),
        stringResource(Res.string.lesson_sub_need_ones, available, removed),
    )
    is SubtractionInstruction.NeedOnesAcrossZero -> LessonCopy(
        stringResource(Res.string.lesson_sub_need_ones_zero_title),
        stringResource(Res.string.lesson_sub_need_ones_zero, available, removed),
    )
    is SubtractionInstruction.TradeHundredsForOnes -> LessonCopy(
        stringResource(Res.string.lesson_sub_trade_hundreds_for_ones_title),
        stringResource(Res.string.lesson_sub_trade_hundreds_for_ones),
    )
    is SubtractionInstruction.SubtractOnes -> {
        if (regrouped) {
            val dots = pluralStringResource(Res.plurals.lesson_count_dots, available, available)
            LessonCopy(
                stringResource(Res.string.lesson_sub_trade_tens_title),
                stringResource(Res.string.lesson_sub_trade_tens, dots, available, removed, remainder),
            )
        } else {
            val ones = pluralStringResource(Res.plurals.lesson_count_ones_lower, available, available)
            LessonCopy(
                stringResource(Res.string.lesson_sub_enough_ones_title),
                stringResource(Res.string.lesson_sub_enough_ones, ones, available, removed, remainder),
            )
        }
    }
    is SubtractionInstruction.NeedTens -> {
        val tens = pluralStringResource(Res.plurals.lesson_count_tens_lower, available, available)
        LessonCopy(
            stringResource(Res.string.lesson_sub_need_tens_title),
            stringResource(Res.string.lesson_sub_need_tens, tens, removed),
        )
    }
    is SubtractionInstruction.SubtractTens -> {
        if (regrouped) {
            val tens = pluralStringResource(Res.plurals.lesson_count_tens_lower, available, available)
            LessonCopy(
                stringResource(Res.string.lesson_sub_trade_hundreds_title),
                stringResource(Res.string.lesson_sub_trade_hundreds, tens, available, removed, remainder),
            )
        } else {
            LessonCopy(
                stringResource(Res.string.lesson_sub_enough_tens_title),
                stringResource(Res.string.lesson_sub_enough_tens, available, removed, remainder),
            )
        }
    }
}

@Composable
internal fun AdditionInstruction.localizedCopy(): LessonCopy = when (this) {
    is AdditionInstruction.Start -> LessonCopy(
        stringResource(Res.string.lesson_add_start_title, top, bottom),
        stringResource(Res.string.lesson_add_start),
    )
    is AdditionInstruction.Column -> {
        val placeLabel = stringResource(
            when (place) {
                Place.Ones -> Res.string.a11y_place_ones
                Place.Tens -> Res.string.a11y_place_tens
                Place.Hundreds -> Res.string.a11y_place_hundreds
            }
        )
        val title = if (carryIn > 0) {
            stringResource(Res.string.lesson_add_column_with_carry_title, placeLabel, left, right, carryIn, total)
        } else {
            stringResource(Res.string.lesson_add_column_title, placeLabel, left, right, total)
        }
        val explanation = if (carryOut > 0) {
            val resource = when (place) {
                Place.Ones -> Res.string.lesson_add_carry_to_tens
                Place.Tens -> Res.string.lesson_add_carry_to_hundreds
                Place.Hundreds -> Res.string.lesson_add_carry_to_thousands
            }
            stringResource(resource, total, writtenDigit, carryOut)
        } else {
            val resource = when (place) {
                Place.Ones -> Res.string.lesson_add_no_carry_ones
                Place.Tens -> Res.string.lesson_add_no_carry_tens
                Place.Hundreds -> Res.string.lesson_add_no_carry_hundreds
            }
            stringResource(resource, total)
        }
        LessonCopy(title, explanation)
    }
    is AdditionInstruction.Finish -> LessonCopy(
        stringResource(Res.string.lesson_add_finish_title, top, bottom, sum),
        stringResource(Res.string.lesson_add_finish, sum),
    )
}

@Composable
internal fun LessonAction.localizedLabel(): String = stringResource(
    when (this) {
        LessonAction.CheckOnes -> Res.string.lesson_check_ones
        LessonAction.CheckTens -> Res.string.lesson_check_tens
        LessonAction.CheckHundreds -> Res.string.lesson_check_hundreds
        LessonAction.UngroupTens -> Res.string.lesson_ungroup_tens
        LessonAction.UngroupHundreds -> Res.string.lesson_ungroup_hundreds
        LessonAction.FinishSubtraction -> Res.string.lesson_finish_subtraction
        LessonAction.FinishAddition -> Res.string.lesson_finish_addition
        LessonAction.StartOver -> Res.string.lesson_start_over
    }
)
