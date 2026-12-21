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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import io.github.chezmose.generateurdemot.data.Dictionary
import io.github.chezmose.generateurdemot.data.FilterSettings
import io.github.chezmose.generateurdemot.data.Word
import io.github.chezmose.generateurdemot.data.WordPicker
import io.github.chezmose.generateurdemot.speech.Speaker
import io.github.chezmose.generateurdemot.ui.share.ShareScreen
import kotlinx.coroutines.Dispatchers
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
fun WordApp(settings: FilterSettings, speaker: Speaker) {
    val context = LocalContext.current
    var screen by rememberSaveable { mutableStateOf(Screen.MAIN) }
    var filter by remember { mutableStateOf(settings.filter) }
    var showWord by remember { mutableStateOf(settings.showWord) }
    var current by remember { mutableStateOf<Word?>(null) }
    val picker = remember { WordPicker() }
    val speakerState by speaker.state.collectAsState()

    val words by produceState<List<Word>?>(initialValue = null) {
        value = withContext(Dispatchers.IO) { loadWords(context) }
    }
    val pool = remember(words, filter) { filter.select(words.orEmpty()) }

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
                showWord = showWord,
                onShowWordChange = {
                    showWord = it
                    settings.showWord = it
                },
                onBack = { screen = Screen.MAIN },
            )
        }
        Screen.MAIN -> MainScreen(
            word = current,
            showWord = showWord,
            loading = words == null,
            dictionaryMissing = words?.isEmpty() == true,
            poolSize = pool.size,
            speakerState = speakerState,
            onNext = {
                picker.next(pool)?.let {
                    current = it
                    speaker.speak(it.text)
                }
            },
            onRepeat = { current?.let { speaker.speak(it.text) } },
            onInstallVoice = { openVoiceSettings(context) },
            onOptions = { screen = Screen.OPTIONS },
            onShare = { screen = Screen.SHARE },
        )
    }
}
