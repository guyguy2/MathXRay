package com.happypuppy.mathx_ray.audio

import android.speech.tts.TextToSpeech
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Locale

class AndroidLessonTtsSpeakerTest {

    private class FakeTtsEngine : TtsEngine {
        val events = mutableListOf<String>()
        var languageResult: Int = TextToSpeech.LANG_AVAILABLE

        override fun setLanguage(locale: Locale): Int {
            events += "setLanguage:${locale.language}"
            return languageResult
        }

        override fun setSpeechRate(speechRate: Float): Int {
            events += "setSpeechRate:$speechRate"
            return TextToSpeech.SUCCESS
        }

        override fun speak(text: String, utteranceId: String): Int {
            events += "speak:$text"
            return TextToSpeech.SUCCESS
        }

        override fun stop(): Int {
            events += "stop"
            return TextToSpeech.SUCCESS
        }

        override fun shutdown() {
            events += "shutdown"
        }
    }

    @Test
    fun `onInit after release never calls setLanguage or speak`() {
        val engine = FakeTtsEngine()
        lateinit var initCallback: (Int) -> Unit
        val speaker = AndroidLessonTtsSpeaker { cb ->
            initCallback = cb
            engine
        }

        speaker.speak("Check the Ones")
        speaker.release()
        initCallback(TextToSpeech.SUCCESS)

        assertEquals(listOf("stop", "shutdown"), engine.events)
    }

    @Test
    fun `queued utterance speaks only after language and speech rate are configured`() {
        val engine = FakeTtsEngine()
        lateinit var initCallback: (Int) -> Unit
        val speaker = AndroidLessonTtsSpeaker { cb ->
            initCallback = cb
            engine
        }

        speaker.speak("Ungroup Tens")
        assertTrue("Should not speak before onInit", engine.events.isEmpty())

        initCallback(TextToSpeech.SUCCESS)

        assertEquals(3, engine.events.size)
        assertTrue(engine.events[0].startsWith("setLanguage:"))
        assertEquals("setSpeechRate:0.95", engine.events[1])
        assertEquals("speak:Ungroup Tens", engine.events[2])
    }

    @Test
    fun `stop clears pending utterance queued before init`() {
        val engine = FakeTtsEngine()
        lateinit var initCallback: (Int) -> Unit
        val speaker = AndroidLessonTtsSpeaker { cb ->
            initCallback = cb
            engine
        }

        speaker.speak("Old step")
        speaker.stop()
        initCallback(TextToSpeech.SUCCESS)

        assertEquals(
            listOf("stop"),
            engine.events.filter { it == "stop" || it.startsWith("speak:") },
        )
    }

    @Test
    fun `synchronous onInit during construction still marks speaker ready`() {
        val engine = FakeTtsEngine()
        val speaker = AndroidLessonTtsSpeaker { cb ->
            cb(TextToSpeech.SUCCESS)
            engine
        }

        speaker.speak("Ready immediately")

        assertTrue(engine.events.any { it == "speak:Ready immediately" })
    }

    @Test
    fun `speak after release is a no-op`() {
        val engine = FakeTtsEngine()
        lateinit var initCallback: (Int) -> Unit
        val speaker = AndroidLessonTtsSpeaker { cb ->
            initCallback = cb
            engine
        }
        initCallback(TextToSpeech.SUCCESS)
        speaker.release()
        val countAfterRelease = engine.events.size

        speaker.speak("Should not speak")

        assertEquals(countAfterRelease, engine.events.size)
    }
}
