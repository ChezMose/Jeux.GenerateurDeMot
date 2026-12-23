package io.github.chezmose.generateurdemot.speech

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin

/**
 * Bips de l'app : un bip sourd (compte à rebours, fin de timer qui approche) et un carillon (temps
 * écoulé). Chaque son est calculé une fois puis rejoué : aucun fichier audio.
 */
class Beeper {
    private val low = track(makeLowBeep())
    private val chime = track(makeChime())

    /** Bip sourd : grave et court (220 Hz qui s'éteint vite). */
    fun beep() = play(low)

    /** Carillon de fin, dans l'esprit d'une annonce en gare. */
    fun chime() = play(chime)

    /** Coupe le carillon, pour qu'il ne couvre pas le mot suivant. */
    fun stopChime() {
        try {
            chime.stop()
        } catch (_: IllegalStateException) {
            // Sortie audio indisponible : rien à couper.
        }
    }

    fun release() {
        low.release()
        chime.release()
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

        /**
         * Trois notes de cloche qui descendent (la, fa dièse, ré) et se fondent l'une dans l'autre.
         * Mélodie propre à l'app : ne pas la remplacer par un jingle de marque, le dépôt est public.
         */
        fun makeChime(): ShortArray {
            val notes = listOf(880.0, 739.99, 587.33)
            val spacing = 0.42
            val duration = 2.4
            return samples(duration) { t ->
                val sum = notes.withIndex().sumOf { (index, frequency) -> bell(frequency, t - index * spacing) }
                // Fondu sur les 200 dernières ms, pour ne pas couper la dernière note net.
                sum / 1.5 * min(1.0, (duration - t) / 0.2)
            }
        }

        /** Note de cloche : attaque franche, longue extinction, les aigus s'éteignent en premier. */
        fun bell(frequency: Double, t: Double): Double {
            if (t < 0) return 0.0
            val wave = tone(frequency, t) * exp(-t * 2.8) +
                0.35 * tone(2 * frequency, t) * exp(-t * 4.5) +
                0.15 * tone(4 * frequency, t) * exp(-t * 9)
            return wave / 1.5 * min(1.0, t / 0.005)
        }
    }
}
