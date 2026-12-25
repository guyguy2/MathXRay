package com.happypuppy.mathx_ray.domain

import kotlin.random.Random

internal const val PARENT_GATE_MAX_ATTEMPTS = 2
internal const val PARENT_GATE_RETRY_COOLDOWN_MS = 2_500L

/**
 * Simple adult multiplication check used as a parent-safe gate before opening an
 * external browser link in a Kids & Families app.
 */
data class ParentGateChallenge(
    val left: Int,
    val right: Int,
    val choices: List<Int>,
) {
    val answer: Int get() = left * right
}

fun generateParentGateChallenge(
    random: Random = Random.Default,
    exclude: Pair<Int, Int>? = null,
): ParentGateChallenge {
    var left = random.nextInt(6, 10)
    var right = random.nextInt(6, 10)
    if (exclude != null) {
        var attempts = 0
        while ((left to right) == exclude && attempts < 16) {
            left = random.nextInt(6, 10)
            right = random.nextInt(6, 10)
            attempts++
        }
        if ((left to right) == exclude) {
            left = if (left == 9) 6 else left + 1
        }
    }
    val answer = left * right
    val offsets = listOf(-4, -3, -2, 2, 3, 4, 6, -6).shuffled(random)
    val distractors = offsets
        .map { answer + it }
        .filter { it > 0 && it != answer }
        .distinct()
        .take(2)
    val choices = (listOf(answer) + distractors).shuffled(random)
    return ParentGateChallenge(left = left, right = right, choices = choices)
}
