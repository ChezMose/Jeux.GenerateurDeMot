package io.github.chezmose.generateurdemot.speech

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin

/**
 * Bip sourd du compte à rebours : un son grave et court (220 Hz qui s'éteint vite), calculé une fois
 * puis rejoué. Aucun fichier audio : le son est généré par l'app.
 */
class Beeper {
    private val samples: ShortArray = makeBeep()

    private val track: AudioTrack = AudioTrack.Builder()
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

    fun beep() {
        try {
            if (track.playState == AudioTrack.PLAYSTATE_PLAYING) track.stop()
            track.reloadStaticData()
            track.play()
        } catch (_: IllegalStateException) {
            // Sortie audio indisponible : le compte à rebours reste visible à l'écran.
        }
    }

    fun release() {
        track.release()
    }

    private companion object {
        const val SAMPLE_RATE = 44_100
        const val DURATION_S = 0.18
        const val FREQUENCY_HZ = 220.0

        fun makeBeep(): ShortArray {
            val count = (SAMPLE_RATE * DURATION_S).toInt()
            return ShortArray(count) { i ->
                val t = i.toDouble() / SAMPLE_RATE
                // Attaque de 5 ms (pas de clic), puis extinction rapide : un son « toc » plutôt qu'un sifflement.
                val envelope = min(1.0, t / 0.005) * exp(-t * 18)
                val wave = sin(2 * PI * FREQUENCY_HZ * t) + 0.25 * sin(2 * PI * 2 * FREQUENCY_HZ * t)
                (wave / 1.25 * envelope * 0.8 * Short.MAX_VALUE).toInt().toShort()
            }
        }
    }
}
