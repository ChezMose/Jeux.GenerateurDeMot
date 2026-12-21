package io.github.chezmose.generateurdemot.speech

import android.content.Context
import android.media.AudioAttributes
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.Locale

/**
 * Lecture à voix haute avec le moteur de synthèse vocale du téléphone (en général « Services vocaux Google »).
 * Le texte est synthétisé à la volée, sur le téléphone : pas de fichier audio par mot, pas de réseau
 * une fois la voix française installée.
 */
class Speaker(context: Context) : TextToSpeech.OnInitListener {

    enum class State {
        /** Le moteur démarre. */
        STARTING,
        READY,
        /** Moteur présent, mais voix française absente : il faut la télécharger dans les réglages. */
        MISSING_FRENCH,
        /** Aucun moteur de synthèse vocale utilisable sur le téléphone. */
        UNAVAILABLE,
    }

    private val _state = MutableStateFlow(State.STARTING)
    val state: StateFlow<State> = _state

    private var initialized = false

    private val tts: TextToSpeech = TextToSpeech(context.applicationContext, this)

    override fun onInit(status: Int) {
        if (status != TextToSpeech.SUCCESS) {
            _state.value = State.UNAVAILABLE
            return
        }
        initialized = true
        tts.setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build(),
        )
        // Un peu plus lent que la normale : un mot isolé doit être bien compris du premier coup.
        tts.setSpeechRate(0.9f)
        checkFrench()
    }

    /** Vérifie à nouveau la voix française, par exemple au retour des réglages après l'avoir installée. */
    fun checkFrench() {
        if (!initialized) return
        val result = tts.setLanguage(Locale.FRANCE)
        _state.value = when (result) {
            TextToSpeech.LANG_MISSING_DATA, TextToSpeech.LANG_NOT_SUPPORTED -> State.MISSING_FRENCH
            else -> State.READY
        }
    }

    fun speak(text: String) {
        if (_state.value != State.READY) return
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "mot")
    }

    fun stop() {
        tts.stop()
    }

    fun shutdown() {
        tts.shutdown()
    }
}
