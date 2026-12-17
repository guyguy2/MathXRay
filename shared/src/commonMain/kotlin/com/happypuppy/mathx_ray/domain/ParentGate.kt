package com.happypuppy.mathx_ray.domain

import kotlin.random.Random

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

fun generateParentGateChallenge(random: Random = Random.Default): ParentGateChallenge {
    val left = random.nextInt(6, 10)
    val right = random.nextInt(6, 10)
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
