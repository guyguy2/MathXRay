package com.happypuppy.mathx_ray.audio

import com.happypuppy.mathx_ray.domain.MathPlace
import com.happypuppy.mathx_ray.domain.SoundPack
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.get
import kotlinx.cinterop.set
import platform.AVFAudio.AVAudioEngine
import platform.AVFAudio.AVAudioFormat
import platform.AVFAudio.AVAudioPCMBuffer
import platform.AVFAudio.AVAudioPlayerNode
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryAmbient
import platform.AVFAudio.setActive
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue

/**
 * Offline classroom sound player for iOS using [AVAudioEngine] + [AVAudioPlayerNode]
 * playing synthesized 22,050 Hz mono PCM buffers from [ClassroomSoundSynth].
 * Uses [AVAudioSessionCategoryAmbient] so the hardware mute switch is respected.
 */
@OptIn(ExperimentalForeignApi::class)
internal class IosSoundPlayer(
    private val soundPackProvider: () -> SoundPack = { SoundPack.Marimba },
    private val isEnabled: () -> Boolean,
) : SoundPlayer {

    private var released = false
    private val caches = mutableMapOf<SoundPack, PackCache>()
    private val clampThud by lazy { ClassroomSoundSynth.synthesizeClampThud() }

    private val monoFormat = AVAudioFormat(
        standardFormatWithSampleRate = SOUND_SAMPLE_RATE.toDouble(),
        channels = 1u,
    )
    private var engine: AVAudioEngine? = null
    private var playerNode: AVAudioPlayerNode? = null

    private fun cacheFor(pack: SoundPack): PackCache =
        caches.getOrPut(pack) { PackCache(pack) }

    override fun playStepPop(stepIndex: Int) {
        playIfEnabled {
            val pops = cacheFor(soundPackProvider()).stepPops
            pops[stepIndex.coerceAtLeast(0) % pops.size]
        }
    }

    override fun playBlockTap(place: MathPlace) {
        playIfEnabled { cacheFor(soundPackProvider()).blockTaps.getValue(place) }
    }

    override fun playRegroupSparkle() {
        playIfEnabled { cacheFor(soundPackProvider()).regroupSparkle }
    }

    override fun playCarrySnap() {
        playIfEnabled { cacheFor(soundPackProvider()).carrySnap }
    }

    override fun playQuizCorrect() {
        playIfEnabled { cacheFor(soundPackProvider()).quizCorrect }
    }

    override fun playQuizHint() {
        playIfEnabled { cacheFor(soundPackProvider()).quizHint }
    }

    override fun playClampThud() {
        playIfEnabled { clampThud }
    }

    override fun playFinishFanfare() {
        playIfEnabled { cacheFor(soundPackProvider()).finishFanfare }
    }

    override fun playPackPreview(pack: SoundPack) {
        playIfEnabled { cacheFor(pack).preview }
    }

    private fun playIfEnabled(pcmProvider: () -> ShortArray) {
        if (released || !isEnabled()) return
        dispatch_async(dispatch_get_main_queue()) {
            if (released || !isEnabled()) return@dispatch_async
            runCatching {
                val pcm = pcmProvider()
                if (pcm.isEmpty()) return@runCatching
                playPcm(pcm)
            }
        }
    }

    private fun ensureEngine(): Pair<AVAudioEngine, AVAudioPlayerNode>? {
        val existingEngine = engine
        val existingPlayer = playerNode
        if (existingEngine != null && existingPlayer != null) {
            if (!existingEngine.running) {
                AVAudioSession.sharedInstance().setActive(true, error = null)
                if (!existingEngine.startAndReturnError(null)) {
                    return null
                }
            }
            return existingEngine to existingPlayer
        }
        val session = AVAudioSession.sharedInstance()
        session.setCategory(AVAudioSessionCategoryAmbient, error = null)
        session.setActive(true, error = null)

        val newEngine = AVAudioEngine()
        val newPlayer = AVAudioPlayerNode()
        newEngine.attachNode(newPlayer)
        newEngine.connect(newPlayer, to = newEngine.mainMixerNode, format = monoFormat)
        newEngine.prepare()
        if (!newEngine.startAndReturnError(null)) {
            return null
        }
        engine = newEngine
        playerNode = newPlayer
        return newEngine to newPlayer
    }

    private fun playPcm(pcm: ShortArray) {
        val (_, player) = ensureEngine() ?: return
        val frameCount = pcm.size.toUInt()
        val buffer = AVAudioPCMBuffer(pCMFormat = monoFormat, frameCapacity = frameCount)
        buffer.frameLength = frameCount
        val channelData = buffer.floatChannelData ?: return
        val samples = channelData[0] ?: return
        val scale = 1f / 32768f
        for (i in pcm.indices) {
            samples[i] = pcm[i] * scale
        }
        player.stop()
        player.scheduleBuffer(buffer, completionHandler = null)
        player.play()
    }

    override fun release() {
        if (released) return
        released = true
        runCatching {
            playerNode?.stop()
            engine?.stop()
            playerNode = null
            engine = null
        }
    }
}
