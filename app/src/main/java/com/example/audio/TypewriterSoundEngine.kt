package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Synthesizes authentic low-latency mechanical typewriter audio effects in pure PCM memory:
 * - crisp metal typebar key clack (with slight pitch variation)
 * - deeper resonant spacebar bar thud
 * - quick backspace spring snap
 * - classic brass carriage-return bell *ding* on Enter
 */
class TypewriterSoundEngine {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val sampleRate = 22050

    private val keyClackA: ShortArray by lazy { generateKeyClack(baseFreq = 2650.0, bodyFreq = 420.0, durationMs = 42) }
    private val keyClackB: ShortArray by lazy { generateKeyClack(baseFreq = 2980.0, bodyFreq = 465.0, durationMs = 38) }
    private val spaceThud: ShortArray by lazy { generateSpacebarThud() }
    private val backspaceSnap: ShortArray by lazy { generateBackspaceSnap() }
    private val carriageBell: ShortArray by lazy { generateCarriageBell() }

    private var toggle = false

    fun playKeyClick(volume: Float) {
        if (volume <= 0.01f) return
        toggle = !toggle
        val sample = if (toggle) keyClackA else keyClackB
        playBuffer(sample, volume.coerceIn(0f, 1f))
    }

    fun playSpacebar(volume: Float) {
        if (volume <= 0.01f) return
        playBuffer(spaceThud, (volume * 0.95f).coerceIn(0f, 1f))
    }

    fun playBackspace(volume: Float) {
        if (volume <= 0.01f) return
        playBuffer(backspaceSnap, (volume * 0.9f).coerceIn(0f, 1f))
    }

    fun playEnter(volume: Float, withBell: Boolean) {
        if (volume <= 0.01f) return
        if (withBell) {
            playBuffer(carriageBell, (volume * 0.72f).coerceIn(0f, 1f))
        } else {
            playBuffer(spaceThud, (volume * 0.85f).coerceIn(0f, 1f))
        }
    }

    private fun playBuffer(pcm: ShortArray, volume: Float) {
        scope.launch {
            runCatching {
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(pcm.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(pcm, 0, pcm.size)
                track.setVolume(volume)
                track.play()
                val durationMs = (pcm.size * 1000L / sampleRate) + 45L
                Thread.sleep(durationMs)
                track.stop()
                track.release()
            }
        }
    }

    private fun generateKeyClack(baseFreq: Double, bodyFreq: Double, durationMs: Int): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count)
        val rng = Random(baseFreq.toInt())
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val noiseBurst = (rng.nextDouble(-1.0, 1.0)) * exp(-t * 210.0)
            val metalRing = sin(2.0 * PI * baseFreq * t) * exp(-t * 165.0) * 0.55
            val keyBody = sin(2.0 * PI * bodyFreq * t) * exp(-t * 95.0) * 0.65
            val secondaryImpact = if (t > 0.008) {
                val dt = t - 0.008
                rng.nextDouble(-0.7, 0.7) * exp(-dt * 260.0) * 0.45
            } else 0.0
            val mixed = (noiseBurst * 0.55 + metalRing + keyBody + secondaryImpact) * 0.65
            out[i] = (mixed.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun generateSpacebarThud(): ShortArray {
        val count = (sampleRate * 65) / 1000
        val out = ShortArray(count)
        val rng = Random(991)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val lowThud = sin(2.0 * PI * 195.0 * t) * exp(-t * 58.0) * 0.8
            val midKnock = sin(2.0 * PI * 340.0 * t) * exp(-t * 110.0) * 0.35
            val springClick = rng.nextDouble(-0.8, 0.8) * exp(-t * 220.0) * 0.38
            val mixed = (lowThud + midKnock + springClick) * 0.72
            out[i] = (mixed.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun generateBackspaceSnap(): ShortArray {
        val count = (sampleRate * 48) / 1000
        val out = ShortArray(count)
        val rng = Random(443)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val ratchet = sin(2.0 * PI * 1450.0 * t) * exp(-t * 180.0) * 0.48
            val spring = sin(2.0 * PI * 520.0 * t) * exp(-t * 130.0) * 0.55
            val noise = rng.nextDouble(-0.9, 0.9) * exp(-t * 240.0) * 0.42
            val mixed = (ratchet + spring + noise) * 0.65
            out[i] = (mixed.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun generateCarriageBell(): ShortArray {
        val count = (sampleRate * 420) / 1000
        val out = ShortArray(count)
        val rng = Random(777)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val click = rng.nextDouble(-0.8, 0.8) * exp(-t * 250.0) * 0.25
            val harmonic1 = sin(2.0 * PI * 2793.8 * t) * exp(-t * 8.5) * 0.45 // F7 crisp bell
            val harmonic2 = sin(2.0 * PI * 5587.6 * t) * exp(-t * 14.0) * 0.20
            val harmonic3 = sin(2.0 * PI * 4186.0 * t) * exp(-t * 11.5) * 0.14
            val mixed = (click + harmonic1 + harmonic2 + harmonic3) * 0.68
            out[i] = (mixed.coerceIn(-1.0, 1.0) * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }
}
