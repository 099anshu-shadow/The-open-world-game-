package com.example.astrava.systems.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.astrava.data.models.RegionId
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

enum class SoundEffect {
    SLASH,
    ARROW,
    SKILL,
    ULTIMATE,
    REACTION,
    HIT,
    DODGE,
    PICKUP,
    PORTAL,
    HEAL,
    UI_CLICK,
    BOSS_ROAR,
    FOOTSTEP
}

/**
 * Zero-churn pooled audio mixer: one persistent streaming AudioTrack mixes ambient biome chords
 * (smoothly cross-faded between regions) with up to 8 simultaneous pre-synthesized SFX voice slots.
 */
class AudioSystem {
    @Volatile var masterVolume: Float = 0.7f
    @Volatile var sfxEnabled: Boolean = true
    @Volatile var bgmEnabled: Boolean = true
    @Volatile private var paused: Boolean = false
    @Volatile private var released: Boolean = false
    @Volatile private var activeRegion: RegionId = RegionId.GREEN_VALLEY

    private val sampleRate = 22050
    private var mixerThread: Thread? = null

    private class Voice {
        @Volatile var active: Boolean = false
        var data: ShortArray = EMPTY_PCM
        var pos: Int = 0
        var gain: Float = 1f
    }

    private val voiceLock = Any()
    private val voices = Array(8) { Voice() }
    private val sfxBank: Map<SoundEffect, ShortArray> by lazy {
        SoundEffect.entries.associateWith { synthesizeSfx(it) }
    }

    fun startAmbient() {
        if (mixerThread != null || released) return
        // Pre-warm SFX bank once off the UI path inside mixer thread
        mixerThread = thread(start = true, isDaemon = true, name = "astrava-mixer") {
            sfxBank
            var track: AudioTrack? = null
            try {
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(2048)
                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
                track.play()

                val chunk = ShortArray(1024)
                var phase1 = 0.0
                var phase2 = 0.0
                var phase3 = 0.0
                var f1 = 196.0
                var f2 = 246.94
                var f3 = 293.66
                var t = 0.0

                while (!released) {
                    if (paused || masterVolume <= 0.01f) {
                        Thread.sleep(45)
                        continue
                    }
                    val target = regionChord(activeRegion)
                    val lfo = 0.65 + 0.35 * sin(t * 0.45)
                    val bgmVol = if (bgmEnabled) masterVolume * 0.08 * lfo else 0.0
                    val sfxVol = if (sfxEnabled) masterVolume * 0.36f else 0f

                    for (i in chunk.indices) {
                        // Smooth frequency glide between regions
                        f1 += (target.first - f1) * 0.0008
                        f2 += (target.second - f2) * 0.0008
                        f3 += (target.third - f3) * 0.0008

                        var mix = 0f
                        if (bgmVol > 0.0001) {
                            val pad = sin(phase1) * 0.45 + sin(phase2) * 0.32 + sin(phase3) * 0.23
                            mix += (pad * bgmVol).toFloat()
                            phase1 += 2.0 * PI * f1 / sampleRate
                            phase2 += 2.0 * PI * f2 / sampleRate
                            phase3 += 2.0 * PI * f3 / sampleRate
                            if (phase1 > 2.0 * PI) phase1 -= 2.0 * PI
                            if (phase2 > 2.0 * PI) phase2 -= 2.0 * PI
                            if (phase3 > 2.0 * PI) phase3 -= 2.0 * PI
                        }

                        if (sfxVol > 0.001f) {
                            for (v in voices) {
                                if (!v.active) continue
                                val p = v.pos
                                val d = v.data
                                if (p < d.size) {
                                    mix += (d[p] / 32767f) * v.gain * sfxVol
                                    v.pos = p + 1
                                } else {
                                    v.active = false
                                }
                            }
                        }

                        chunk[i] = (mix.coerceIn(-0.98f, 0.98f) * 32767f).toInt().toShort()
                    }
                    t += chunk.size.toDouble() / sampleRate
                    track.write(chunk, 0, chunk.size)
                }
            } catch (_: Throwable) {
                // Gracefully degrade if audio hardware is unavailable
            } finally {
                runCatching { track?.stop() }
                runCatching { track?.release() }
            }
        }
    }

    fun setRegion(regionId: RegionId) {
        activeRegion = regionId
    }

    fun playSfx(effect: SoundEffect) = playSpatialSfx(effect, 0f)

    /** Plays a pre-synthesized SFX voice with linear 3D distance attenuation (0 = near, 1 = far). */
    fun playSpatialSfx(effect: SoundEffect, distanceNorm: Float) {
        if (released || paused || !sfxEnabled || masterVolume <= 0.01f) return
        val gain = (1f - distanceNorm.coerceIn(0f, 1f) * 0.8f)
        val pcm = sfxBank[effect] ?: return
        synchronized(voiceLock) {
            val slot = voices.firstOrNull { !it.active } ?: voices[0]
            slot.data = pcm
            slot.pos = 0
            slot.gain = if (effect == SoundEffect.FOOTSTEP) gain * 0.30f else gain
            slot.active = true
        }
    }

    private fun synthesizeSfx(effect: SoundEffect): ShortArray {
        val (durationSec, startFreq, endFreq, harmonic) = when (effect) {
            SoundEffect.SLASH -> Quad(0.11f, 520f, 160f, 0.35f)
            SoundEffect.ARROW -> Quad(0.12f, 880f, 340f, 0.25f)
            SoundEffect.SKILL -> Quad(0.24f, 320f, 760f, 0.45f)
            SoundEffect.ULTIMATE -> Quad(0.45f, 220f, 920f, 0.60f)
            SoundEffect.REACTION -> Quad(0.28f, 640f, 1180f, 0.50f)
            SoundEffect.HIT -> Quad(0.08f, 190f, 75f, 0.40f)
            SoundEffect.DODGE -> Quad(0.10f, 420f, 660f, 0.20f)
            SoundEffect.PICKUP -> Quad(0.18f, 587f, 880f, 0.35f)
            SoundEffect.PORTAL -> Quad(0.38f, 261f, 659f, 0.50f)
            SoundEffect.HEAL -> Quad(0.32f, 440f, 660f, 0.30f)
            SoundEffect.UI_CLICK -> Quad(0.05f, 680f, 520f, 0.15f)
            SoundEffect.BOSS_ROAR -> Quad(0.50f, 145f, 58f, 0.65f)
            SoundEffect.FOOTSTEP -> Quad(0.045f, 130f, 62f, 0.45f)
        }
        val numSamples = (sampleRate * durationSec).toInt().coerceAtLeast(256)
        val samples = ShortArray(numSamples)
        var phase = 0.0
        for (i in 0 until numSamples) {
            val u = i.toFloat() / numSamples
            val freq = startFreq + (endFreq - startFreq) * u
            val env = exp(-u * 4.5f) * (1f - u * 0.15f)
            val tone = sin(phase) * (1f - harmonic) + sin(phase * 1.5) * harmonic
            samples[i] = (tone * env * Short.MAX_VALUE).toInt().coerceIn(-32767, 32767).toShort()
            phase += 2.0 * PI * freq / sampleRate
        }
        return samples
    }

    fun pause() {
        paused = true
    }

    fun resume() {
        paused = false
    }

    fun release() {
        released = true
        mixerThread = null
    }

    private fun regionChord(regionId: RegionId): Triple<Double, Double, Double> = when (regionId) {
        RegionId.GREEN_VALLEY -> Triple(196.0, 246.94, 293.66)
        RegionId.FROST_KINGDOM -> Triple(220.0, 261.63, 329.63)
        RegionId.DESERT_REALM -> Triple(174.61, 220.0, 261.63)
        RegionId.SHADOW_FOREST -> Triple(146.83, 174.61, 220.0)
        RegionId.SKY_KINGDOM -> Triple(261.63, 329.63, 392.0)
        RegionId.CAMP_SANCTUARY -> Triple(196.0, 246.94, 329.63)
    }

    private data class Quad(val a: Float, val b: Float, val c: Float, val d: Float)

    companion object {
        private val EMPTY_PCM = ShortArray(0)
    }
}
