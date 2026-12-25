package com.happypuppy.mathx_ray.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

private const val STEP_UTTERANCE_ID = "mathxray_step"

internal interface TtsEngine {
    fun setLanguage(locale: Locale): Int
    fun setSpeechRate(speechRate: Float): Int
    fun speak(text: String, utteranceId: String): Int
    fun stop(): Int
    fun shutdown()
}

private class PlatformTtsEngine(
    context: Context,
    onInit: (Int) -> Unit,
) : TtsEngine {
    private val tts = TextToSpeech(context.applicationContext, onInit)

    override fun setLanguage(locale: Locale): Int = tts.setLanguage(locale)

    override fun setSpeechRate(speechRate: Float): Int = tts.setSpeechRate(speechRate)

    override fun speak(text: String, utteranceId: String): Int =
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)

    override fun stop(): Int = tts.stop()

    override fun shutdown() = tts.shutdown()
}

/**
 * Offline Android TextToSpeech helper for reading lesson steps aloud on demand.
 * Degrades cleanly to a no-op if a TTS engine is unavailable.
 */
internal class AndroidLessonTtsSpeaker internal constructor(
    engineFactory: ((Int) -> Unit) -> TtsEngine?,
) : LessonTtsSpeaker {

    constructor(context: Context) : this(
        engineFactory = { onInit -> PlatformTtsEngine(context, onInit) },
    )

    private val lock = Any()
    private var engine: TtsEngine? = null
    private var initStatus: Int? = null
    private var ready = false
    private var released = false
    private var pendingText: String? = null

    init {
        val created = runCatching { engineFactory(::handleInit) }.getOrNull()
        var pendingStatus: Int? = null
        var shouldShutdown = false
        synchronized(lock) {
            if (released) {
                shouldShutdown = created != null
            } else {
                engine = created
                pendingStatus = initStatus
            }
        }
        if (shouldShutdown && created != null) {
            runCatching { created.shutdown() }
        } else if (created != null && pendingStatus == TextToSpeech.SUCCESS) {
            completeInit(created)
        }
    }

    private fun handleInit(status: Int) {
        val targetEngine: TtsEngine?
        val alreadyReleased: Boolean
        synchronized(lock) {
            initStatus = status
            alreadyReleased = released
            targetEngine = engine
        }
        if (alreadyReleased) {
            if (targetEngine != null) {
                runCatching { targetEngine.shutdown() }
            }
            return
        }
        if (status == TextToSpeech.SUCCESS && targetEngine != null) {
            completeInit(targetEngine)
        }
    }

    private fun completeInit(targetEngine: TtsEngine) {
        runCatching {
            val localeResult = targetEngine.setLanguage(Locale.getDefault())
            if (localeResult == TextToSpeech.LANG_MISSING_DATA ||
                localeResult == TextToSpeech.LANG_NOT_SUPPORTED
            ) {
                targetEngine.setLanguage(Locale.US)
            }
            targetEngine.setSpeechRate(0.95f)
        }
        var shouldShutdown = false
        val queued = synchronized(lock) {
            if (released) {
                shouldShutdown = true
                null
            } else {
                ready = true
                pendingText.also { pendingText = null }
            }
        }
        if (shouldShutdown) {
            runCatching { targetEngine.shutdown() }
            return
        }
        if (queued != null) {
            runCatching { targetEngine.speak(queued, STEP_UTTERANCE_ID) }
        }
    }

    override fun speak(text: String) {
        if (text.isBlank()) return
        val targetEngine = synchronized(lock) {
            if (released) return
            val current = engine ?: return
            if (ready) {
                current
            } else {
                pendingText = text
                null
            }
        } ?: return
        runCatching { targetEngine.speak(text, STEP_UTTERANCE_ID) }
    }

    override fun stop() {
        val targetEngine = synchronized(lock) {
            pendingText = null
            engine
        }
        runCatching { targetEngine?.stop() }
    }

    override fun release() {
        val targetEngine = synchronized(lock) {
            if (released) return
            released = true
            ready = false
            pendingText = null
            engine.also { engine = null }
        }
        runCatching {
            targetEngine?.stop()
            targetEngine?.shutdown()
        }
    }
}
