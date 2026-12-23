package io.github.chezmose.generateurdemot.speech

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin

/**
 * Bips de l'app : un bip sourd (compte à rebours, fin de timer qui approche) et un bip strident (temps
 * écoulé). Chaque son est calculé une fois puis rejoué : aucun fichier audio.
 */
class Beeper {
    private val low = track(makeLowBeep())
    private val shrill = track(makeShrillBeep())

    /** Bip sourd : grave et court (220 Hz qui s'éteint vite). */
    fun beep() = play(low)

    /** Bip strident : aigu et long, pour l'entendre sans regarder l'écran. */
    fun alarm() = play(shrill)

    fun release() {
        low.release()
        shrill.release()
    }

    private fun play(track: AudioTrack) {
        try {
            if (track.playState == AudioTrack.PLAYSTATE_PLAYING) track.stop()
            track.reloadStaticData()
            track.play()
        } catch (_: IllegalStateException) {
            // Sortie audio indisponible : le compte à rebours et le timer restent visibles à l'écran.
        }
    }

    private companion object {
        const val SAMPLE_RATE = 44_100

        fun track(samples: ShortArray): AudioTrack = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build(),
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build(),
            )
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(samples.size * 2)
            .build()
            .also { it.write(samples, 0, samples.size) }

        /** Calcule un son d'après son amplitude (entre -1 et 1) à chaque instant, en secondes. */
        fun samples(duration: Double, wave: (Double) -> Double): ShortArray =
            ShortArray((SAMPLE_RATE * duration).toInt()) { i ->
                (wave(i.toDouble() / SAMPLE_RATE) * 0.8 * Short.MAX_VALUE).toInt().toShort()
            }

        fun tone(frequency: Double, t: Double): Double = sin(2 * PI * frequency * t)

        fun makeLowBeep(): ShortArray = samples(0.18) { t ->
            // Attaque de 5 ms (pas de clic), puis extinction rapide : un son « toc » plutôt qu'un sifflement.
            val envelope = min(1.0, t / 0.005) * exp(-t * 18)
            (tone(220.0, t) + 0.25 * tone(440.0, t)) / 1.25 * envelope
        }

        fun makeShrillBeep(): ShortArray {
            val duration = 0.9
            return samples(duration) { t ->
                // Volume constant, avec 5 ms de montée et de descente (pas de clic). Les harmoniques impaires
                // donnent le timbre perçant d'un réveil.
                val envelope = min(1.0, min(t, duration - t) / 0.005)
                (tone(2000.0, t) + 0.33 * tone(6000.0, t) + 0.2 * tone(10_000.0, t)) / 1.53 * envelope
            }
        }
    }
}
