package com.happypuppy.mathx_ray.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import androidx.compose.runtime.staticCompositionLocalOf
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

interface SoundPlayer {
    fun playStepPop(stepIndex: Int)
    fun playRegroupSparkle()
    fun playClampThud()
    fun playFinishFanfare()
}

object NoOpSoundPlayer : SoundPlayer {
    override fun playStepPop(stepIndex: Int) = Unit
    override fun playRegroupSparkle() = Unit
    override fun playClampThud() = Unit
    override fun playFinishFanfare() = Unit
}

val LocalSoundPlayer = staticCompositionLocalOf<SoundPlayer> { NoOpSoundPlayer }

/**
 * Lightweight offline classroom sound player using synthesized PCM played via [AudioTrack].
 * Runs strictly off the main thread and degrades silently if audio hardware is unavailable.
 */
class AndroidSoundPlayer(
    private val isEnabled: () -> Boolean,
) : SoundPlayer {

    private val released = AtomicBoolean(false)
    private val executor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "MathXRay-Sound").apply { isDaemon = true }
    }

    private val stepPops by lazy { List(5) { idx -> ClassroomSoundSynth.synthesizeStepPop(idx) } }
    private val regroupSparkle by lazy { ClassroomSoundSynth.synthesizeRegroupSparkle() }
    private val clampThud by lazy { ClassroomSoundSynth.synthesizeClampThud() }
    private val finishFanfare by lazy { ClassroomSoundSynth.synthesizeFinishFanfare() }

    private var activeTrack: AudioTrack? = null

    override fun playStepPop(stepIndex: Int) {
        enqueue { stepPops[stepIndex.coerceAtLeast(0) % stepPops.size] }
    }

    override fun playRegroupSparkle() {
        enqueue { regroupSparkle }
    }

    override fun playClampThud() {
        enqueue { clampThud }
    }

    override fun playFinishFanfare() {
        enqueue { finishFanfare }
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
