package com.happypuppy.mathx_ray.domain

enum class MathSticker(val id: String) {
    FirstSpark("first_spark"),
    RegroupRookie("regroup_rookie"),
    ZeroHero("zero_hero"),
    ThousandBuilder("thousand_builder"),
    QuizStarter("quiz_starter"),
    FiveStarSolver("five_star_solver"),
    QuizChamp("quiz_champ"),
    TenStarMaster("ten_star_master");

    companion object {
        fun fromId(id: String): MathSticker? = entries.firstOrNull { it.id == id }
    }
}

/**
 * Pure evaluator returning any newly unlocked [MathSticker]s after solving a problem.
 */
fun evaluateNewStickers(
    currentUnlocked: Set<String>,
    newSolvedCount: Int,
    newQuizSolvedCount: Int,
    hadRegroup: Boolean,
    hadAcrossZero: Boolean,
    reachedThousand: Boolean,
    wasQuiz: Boolean,
): Set<MathSticker> {
    val earned = linkedSetOf<MathSticker>()
    fun grantIfNew(sticker: MathSticker, condition: Boolean) {
        if (condition && sticker.id !in currentUnlocked) {
            earned += sticker
        }
    }

    grantIfNew(MathSticker.FirstSpark, newSolvedCount >= 1)
    grantIfNew(MathSticker.RegroupRookie, hadRegroup)
    grantIfNew(MathSticker.ZeroHero, hadAcrossZero)
    grantIfNew(MathSticker.ThousandBuilder, reachedThousand)
    grantIfNew(MathSticker.QuizStarter, wasQuiz && newQuizSolvedCount >= 1)
    grantIfNew(MathSticker.FiveStarSolver, newSolvedCount >= 5)
    grantIfNew(MathSticker.QuizChamp, wasQuiz && newQuizSolvedCount >= 5)
    grantIfNew(MathSticker.TenStarMaster, newSolvedCount >= 10)
    return earned
}
