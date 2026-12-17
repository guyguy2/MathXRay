package com.happypuppy.mathx_ray.audio

import androidx.compose.runtime.staticCompositionLocalOf
import com.happypuppy.mathx_ray.domain.MathPlace
import com.happypuppy.mathx_ray.domain.SoundPack

interface SoundPlayer {
    fun playStepPop(stepIndex: Int)
    fun playBlockTap(place: MathPlace)
    fun playRegroupSparkle()
    fun playCarrySnap()
    fun playQuizCorrect()
    fun playQuizHint()
    fun playClampThud()
    fun playFinishFanfare()
    fun playPackPreview(pack: SoundPack)
    fun release() = Unit
}

object NoOpSoundPlayer : SoundPlayer {
    override fun playStepPop(stepIndex: Int) = Unit
    override fun playBlockTap(place: MathPlace) = Unit
    override fun playRegroupSparkle() = Unit
    override fun playCarrySnap() = Unit
    override fun playQuizCorrect() = Unit
    override fun playQuizHint() = Unit
    override fun playClampThud() = Unit
    override fun playFinishFanfare() = Unit
    override fun playPackPreview(pack: SoundPack) = Unit
}

val LocalSoundPlayer = staticCompositionLocalOf<SoundPlayer> { NoOpSoundPlayer }

internal class PackCache(pack: SoundPack) {
    val stepPops by lazy { List(5) { idx -> ClassroomSoundSynth.synthesizeStepPop(idx, pack) } }
    val blockTaps by lazy {
        MathPlace.entries.associateWith { place -> ClassroomSoundSynth.synthesizeBlockTap(place, pack) }
    }
    val regroupSparkle by lazy { ClassroomSoundSynth.synthesizeRegroupSparkle(pack) }
    val carrySnap by lazy { ClassroomSoundSynth.synthesizeCarrySnap(pack) }
    val quizCorrect by lazy { ClassroomSoundSynth.synthesizeQuizCorrect(pack) }
    val quizHint by lazy { ClassroomSoundSynth.synthesizeQuizHint(pack) }
    val finishFanfare by lazy { ClassroomSoundSynth.synthesizeFinishFanfare(pack) }
    val preview by lazy { ClassroomSoundSynth.synthesizePackPreview(pack) }
}
