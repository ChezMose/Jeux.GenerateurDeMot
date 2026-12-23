package io.github.chezmose.generateurdemot.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.speech.tts.TextToSpeech
import androidx.activity.compose.BackHandler
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import io.github.chezmose.generateurdemot.data.Dictionary
import io.github.chezmose.generateurdemot.data.FilterSettings
import io.github.chezmose.generateurdemot.data.Word
import io.github.chezmose.generateurdemot.data.WordPicker
import io.github.chezmose.generateurdemot.speech.Beeper
import io.github.chezmose.generateurdemot.speech.Speaker
import io.github.chezmose.generateurdemot.ui.share.ShareScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException

private val WordColors = darkColorScheme(
    primary = Color(0xFF80CBC4),
    onPrimary = Color(0xFF00332E),
    background = Color(0xFF121212),
    surface = Color(0xFF121212),
)

/** Thème sombre, comme Buzzer. */
@Composable
fun WordTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = WordColors, content = content)
}

private enum class Screen { MAIN, OPTIONS, SHARE }

private const val COUNTDOWN_FROM = 3

/** Liste de mots copiée dans les assets à la compilation. Vide si elle manque (compilation locale). */
private fun loadWords(context: Context): List<Word> = try {
    context.assets.open("mots.md").bufferedReader().use { Dictionary.parse(it.readText()) }
} catch (_: IOException) {
    emptyList()
}

/** Ouvre l'installation des voix du moteur de synthèse vocale, à défaut ses réglages. */
private fun openVoiceSettings(context: Context) {
    val intents = listOf(
        Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA),
        Intent("com.android.settings.TTS_SETTINGS"),
    )
    for (intent in intents) {
        try {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            return
        } catch (_: ActivityNotFoundException) {
            // essayer le suivant
        }
    }
}

@Composable
fun WordApp(settings: FilterSettings, speaker: Speaker, beeper: Beeper) {
    val context = LocalContext.current
    var screen by rememberSaveable { mutableStateOf(Screen.MAIN) }
    var filter by remember { mutableStateOf(settings.filter) }
    var speakWord by remember { mutableStateOf(settings.speakWord) }
    var showWord by remember { mutableStateOf(settings.showWord) }
    var countdownEnabled by remember { mutableStateOf(settings.countdown) }
    var current by remember { mutableStateOf<Word?>(null) }
    // Compte à rebours en cours (3, 2, 1), null sinon. Le mot reste caché jusqu'à la fin.
    var countdown by remember { mutableStateOf<Int?>(null) }
    var countdownJob by remember { mutableStateOf<Job?>(null) }
    val scope = rememberCoroutineScope()
    val picker = remember { WordPicker() }
    val speakerState by speaker.state.collectAsState()

    val words by produceState<List<Word>?>(initialValue = null) {
        value = withContext(Dispatchers.IO) { loadWords(context) }
    }
    val pool = remember(words, filter) { filter.select(words.orEmpty()) }

    fun cancelCountdown() {
        // Remis à zéro ici, et non dans la coroutine annulée : elle se termine plus tard et effacerait
        // le compte à rebours suivant.
        countdownJob?.cancel()
        countdownJob = null
        countdown = null
    }

    fun drawWord() {
        val word = picker.next(pool) ?: return
        cancelCountdown()
        speaker.stop()
        current = word
        if (!countdownEnabled) {
            if (speakWord) speaker.speak(word.text)
            return
        }
        // Trois bips à une seconde d'intervalle, puis le mot : celui qui a appuyé a le temps de prendre son stylo.
        countdownJob = scope.launch {
            for (n in COUNTDOWN_FROM downTo 1) {
                countdown = n
                beeper.beep()
                delay(1_000)
            }
            countdown = null
            if (speakWord) speaker.speak(word.text)
        }
    }

    when (screen) {
        Screen.SHARE -> {
            BackHandler { screen = Screen.MAIN }
            ShareScreen(onBack = { screen = Screen.MAIN })
        }
        Screen.OPTIONS -> {
            BackHandler { screen = Screen.MAIN }
            OptionsScreen(
                words = words.orEmpty(),
                filter = filter,
                onFilterChange = {
                    filter = it
                    settings.filter = it
                },
                speakWord = speakWord,
                onSpeakWordChange = {
                    speakWord = it
                    settings.speakWord = it
                },
                showWord = showWord,
                onShowWordChange = {
                    showWord = it
                    settings.showWord = it
                },
                countdownEnabled = countdownEnabled,
                onCountdownChange = {
                    countdownEnabled = it
                    settings.countdown = it
                },
                onBack = { screen = Screen.MAIN },
            )
        }
        Screen.MAIN -> MainScreen(
            word = current,
            countdown = countdown,
            speakWord = speakWord,
            showWord = showWord,
            loading = words == null,
            dictionaryMissing = words?.isEmpty() == true,
            poolSize = pool.size,
            speakerState = speakerState,
            onNext = { drawWord() },
            onRepeat = { current?.let { speaker.speak(it.text) } },
            onInstallVoice = { openVoiceSettings(context) },
            onOptions = {
                cancelCountdown()
                screen = Screen.OPTIONS
            },
            onShare = {
                cancelCountdown()
                screen = Screen.SHARE
            },
        )
    }
}
