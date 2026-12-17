package com.happypuppy.mathx_ray.audio

import platform.AVFAudio.AVSpeechBoundary
import platform.AVFAudio.AVSpeechSynthesisVoice
import platform.AVFAudio.AVSpeechSynthesizer
import platform.AVFAudio.AVSpeechUtterance
import platform.AVFAudio.AVSpeechUtteranceDefaultSpeechRate
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

/**
 * Offline iOS Text-to-Speech helper backed by [AVSpeechSynthesizer].
 * Interrupts active speech immediately on step change or disposal.
 */
internal class IosLessonTtsSpeaker : LessonTtsSpeaker {
    private val synthesizer = AVSpeechSynthesizer()
    private val voice: AVSpeechSynthesisVoice? = AVSpeechSynthesisVoice.voiceWithLanguage("en-US")

    override fun speak(text: String) {
        if (text.isBlank()) return
        dispatch_async(dispatch_get_main_queue()) {
            runCatching {
                if (synthesizer.speaking) {
                    synthesizer.stopSpeakingAtBoundary(AVSpeechBoundary.AVSpeechBoundaryImmediate)
                }
                val utterance = AVSpeechUtterance(string = text).apply {
                    this.voice = this@IosLessonTtsSpeaker.voice
                    this.rate = AVSpeechUtteranceDefaultSpeechRate * 0.95f
                }
                synthesizer.speakUtterance(utterance)
            }
        }
    }

    override fun stop() {
        dispatch_async(dispatch_get_main_queue()) {
            runCatching {
                if (synthesizer.speaking) {
                    synthesizer.stopSpeakingAtBoundary(AVSpeechBoundary.AVSpeechBoundaryImmediate)
                }
            }
        }
    }

    override fun release() {
        stop()
    }
}
