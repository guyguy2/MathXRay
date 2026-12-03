package com.happypuppy.mathx_ray.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.staticCompositionLocalOf
import java.util.Locale

internal interface LessonTtsSpeaker {
    fun speak(text: String)
    fun stop()
}

internal object NoOpLessonTtsSpeaker : LessonTtsSpeaker {
    override fun speak(text: String) = Unit
    override fun stop() = Unit
}

internal val LocalTtsSpeaker = staticCompositionLocalOf<LessonTtsSpeaker> { NoOpLessonTtsSpeaker }

/**
 * Offline Android TextToSpeech helper for reading lesson steps aloud on demand.
 * Degrades cleanly to a no-op if a TTS engine is unavailable.
 */
internal class AndroidLessonTtsSpeaker(context: Context) : LessonTtsSpeaker {
    private var ready = false
    private var pendingText: String? = null

    private val tts: TextToSpeech? = runCatching {
        TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ready = true
                tts?.let { engine ->
                    val localeResult = engine.setLanguage(Locale.getDefault())
                    if (localeResult == TextToSpeech.LANG_MISSING_DATA ||
                        localeResult == TextToSpeech.LANG_NOT_SUPPORTED
                    ) {
                        engine.setLanguage(Locale.US)
                    }
                    engine.setSpeechRate(0.95f)
                    pendingText?.let { queued ->
                        pendingText = null
                        engine.speak(queued, TextToSpeech.QUEUE_FLUSH, null, "mathxray_step")
                    }
                }
            }
        }
    }.getOrNull()

    override fun speak(text: String) {
        if (text.isBlank()) return
        val engine = tts ?: return
        if (ready) {
            runCatching {
                engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "mathxray_step")
            }
        } else {
            pendingText = text
        }
    }

    override fun stop() {
        pendingText = null
        runCatching { tts?.stop() }
    }

    fun release() {
        pendingText = null
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
    }
}
