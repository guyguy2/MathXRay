package com.happypuppy.mathx_ray.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import androidx.compose.runtime.staticCompositionLocalOf
import com.happypuppy.mathx_ray.domain.MathPlace
import com.happypuppy.mathx_ray.domain.SoundPack
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

internal interface SoundPlayer {
    fun playStepPop(stepIndex: Int)
    fun playBlockTap(place: MathPlace)
    fun playRegroupSparkle()
    fun playCarrySnap()
    fun playQuizCorrect()
    fun playQuizHint()
    fun playClampThud()
    fun playFinishFanfare()
    fun playPackPreview(pack: SoundPack)
}

internal object NoOpSoundPlayer : SoundPlayer {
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

internal val LocalSoundPlayer = staticCompositionLocalOf<SoundPlayer> { NoOpSoundPlayer }

private class PackCache(pack: SoundPack) {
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

/**
 * Lightweight offline classroom sound player using synthesized PCM played via [AudioTrack].
 * Runs strictly off the main thread and degrades silently if audio hardware is unavailable.
 */
internal class AndroidSoundPlayer(
    private val soundPackProvider: () -> SoundPack = { SoundPack.Marimba },
    private val isEnabled: () -> Boolean,
) : SoundPlayer {

    private val released = AtomicBoolean(false)
    private val executor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "MathXRay-Sound").apply { isDaemon = true }
    }

    private val caches = ConcurrentHashMap<SoundPack, PackCache>()
    private val clampThud by lazy { ClassroomSoundSynth.synthesizeClampThud() }

    private var activeTrack: AudioTrack? = null

    private fun cacheFor(pack: SoundPack): PackCache =
        caches.computeIfAbsent(pack) { PackCache(it) }

    override fun playStepPop(stepIndex: Int) {
        enqueue {
            val pops = cacheFor(soundPackProvider()).stepPops
            pops[stepIndex.coerceAtLeast(0) % pops.size]
        }
    }

    override fun playBlockTap(place: MathPlace) {
        enqueue {
            cacheFor(soundPackProvider()).blockTaps.getValue(place)
        }
    }

    override fun playRegroupSparkle() {
        enqueue { cacheFor(soundPackProvider()).regroupSparkle }
    }

    override fun playCarrySnap() {
        enqueue { cacheFor(soundPackProvider()).carrySnap }
    }

    override fun playQuizCorrect() {
        enqueue { cacheFor(soundPackProvider()).quizCorrect }
    }

    override fun playQuizHint() {
        enqueue { cacheFor(soundPackProvider()).quizHint }
    }

    override fun playClampThud() {
        enqueue { clampThud }
    }

    override fun playFinishFanfare() {
        enqueue { cacheFor(soundPackProvider()).finishFanfare }
    }

    override fun playPackPreview(pack: SoundPack) {
        enqueue { cacheFor(pack).preview }
    }

    private fun enqueue(pcmProvider: () -> ShortArray) {
        if (released.get() || !isEnabled()) return
        runCatching {
            executor.execute {
                if (released.get() || !isEnabled()) return@execute
                playPcm(pcmProvider())
            }
        }
    }

    private fun playPcm(pcm: ShortArray) {
        runCatching {
            releaseActiveTrack()
            val bytes = pcm.size * Short.SIZE_BYTES
            val attributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            val format = AudioFormat.Builder()
                .setSampleRate(SOUND_SAMPLE_RATE)
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build()
            val track = AudioTrack.Builder()
                .setAudioAttributes(attributes)
                .setAudioFormat(format)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(bytes)
                .build()
            if (track.state == AudioTrack.STATE_INITIALIZED) {
                track.write(pcm, 0, pcm.size)
                track.play()
                activeTrack = track
            } else {
                track.release()
            }
        }
    }

    private fun releaseActiveTrack() {
        activeTrack?.let { track ->
            runCatching {
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    track.stop()
                }
                track.release()
            }
            activeTrack = null
        }
    }

    fun release() {
        if (released.compareAndSet(false, true)) {
            runCatching {
                executor.execute { releaseActiveTrack() }
                executor.shutdown()
            }
        }
    }
}
