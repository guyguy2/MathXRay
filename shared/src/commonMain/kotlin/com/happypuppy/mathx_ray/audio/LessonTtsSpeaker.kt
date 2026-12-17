package com.happypuppy.mathx_ray.audio

import androidx.compose.runtime.staticCompositionLocalOf

interface LessonTtsSpeaker {
    fun speak(text: String)
    fun stop()
    fun release() = Unit
}

object NoOpLessonTtsSpeaker : LessonTtsSpeaker {
    override fun speak(text: String) = Unit
    override fun stop() = Unit
}

val LocalTtsSpeaker = staticCompositionLocalOf<LessonTtsSpeaker> { NoOpLessonTtsSpeaker }
