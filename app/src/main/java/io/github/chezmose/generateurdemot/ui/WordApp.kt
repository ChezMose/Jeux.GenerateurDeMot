package io.github.chezmose.generateurdemot.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import android.speech.tts.TextToSpeech
import androidx.activity.compose.BackHandler
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.platform.LocalView
import io.github.chezmose.generateurdemot.data.BannedWords
import io.github.chezmose.generateurdemot.data.Dictionary
import io.github.chezmose.generateurdemot.data.FilterSettings
import io.github.chezmose.generateurdemot.data.RoundTimer
import io.github.chezmose.generateurdemot.data.Word
import io.github.chezmose.generateurdemot.data.WordPicker
import io.github.chezmose.generateurdemot.speech.Beeper
import io.github.chezmose.generateurdemot.speech.Speaker
import io.github.chezmose.generateurdemot.ui.share.BannedScreen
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

private enum class Screen { MAIN, OPTIONS, SHARE, BANNED }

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
    var timerEnabled by remember { mutableStateOf(settings.timer) }
    var timerSeconds by remember { mutableStateOf(settings.timerSeconds) }
    var banned by remember { mutableStateOf(settings.banned) }
    var current by remember { mutableStateOf<Word?>(null) }
    // Compte à rebours en cours (3, 2, 1), null sinon. Le mot reste caché jusqu'à la fin.
    var countdown by remember { mutableStateOf<Int?>(null) }
    // Secondes restantes au timer, 0 quand le temps est écoulé, null sans timer.
    var timeLeft by remember { mutableStateOf<Int?>(null) }
    // Manche en cours : compte à rebours, lecture du mot, puis timer.
    var roundJob by remember { mutableStateOf<Job?>(null) }
    val scope = rememberCoroutineScope()
    val picker = remember { WordPicker() }
    val speakerState by speaker.state.collectAsState()

    val words by produceState<List<Word>?>(initialValue = null) {
        value = withContext(Dispatchers.IO) { loadWords(context) }
    }
    val allowed = remember(words, banned) { banned.removeFrom(words.orEmpty()) }
    val pool = remember(allowed, filter) { filter.select(allowed) }

    fun updateBanned(value: BannedWords) {
        banned = value
        settings.banned = value
    }

    fun cancelRound() {
        // Remis à zéro ici, et non dans la coroutine annulée : elle se termine plus tard et effacerait
        // l'affichage de la manche suivante.
        roundJob?.cancel()
        beeper.stopChime()
        roundJob = null
        countdown = null
        timeLeft = null
    }

    suspend fun runTimer(seconds: Int) {
        val end = SystemClock.elapsedRealtime() + seconds * 1_000L
        for (left in seconds downTo 1) {
            // Calé sur l'horloge : les retards ne s'accumulent pas d'une seconde à l'autre.
            val next = end - (left - 1) * 1_000L
            timeLeft = left
            // Pas de rafale de bips en retard si l'app a été mise en pause par le téléphone.
            if (RoundTimer.beepsAt(left) && SystemClock.elapsedRealtime() < next) beeper.beep()
            delay(next - SystemClock.elapsedRealtime())
        }
        timeLeft = 0
        if (SystemClock.elapsedRealtime() < end + 1_000) beeper.chime()
    }

    /** Donne le mot : trois bips si demandé, puis la lecture, puis le timer une fois la lecture finie. */
    fun startRound(word: Word, withCountdown: Boolean) {
        cancelRound()
        speaker.stop()
        roundJob = scope.launch {
            if (withCountdown) {
                // À une seconde d'intervalle : celui qui a appuyé a le temps de prendre son stylo.
                for (n in COUNTDOWN_FROM downTo 1) {
                    countdown = n
                    beeper.beep()
                    delay(1_000)
                }
                countdown = null
            }
            if (speakWord) speaker.speakAndWait(word.text)
            if (timerEnabled) runTimer(timerSeconds)
        }
    }

    fun drawWord() {
        val word = picker.next(pool) ?: return
        current = word
        startRound(word, withCountdown = countdownEnabled)
    }

    fun repeatWord() {
        val word = current ?: return
        // Réécouter coupe la première lecture : on la reprend, pour que le timer attende bien la fin.
        val timerPending = timerEnabled && timeLeft == null && roundJob?.isActive == true
        if (timerPending) startRound(word, withCountdown = false) else speaker.speak(word.text)
    }

    fun banWord() {
        val word = current ?: return
        cancelRound()
        speaker.stop()
        picker.remove(word)
        current = null
        updateBanned(banned.ban(word.text))
    }

    // L'écran ne doit pas se mettre en veille pendant que le timer tourne.
    val timerRunning = (timeLeft ?: 0) > 0
    val view = LocalView.current
    DisposableEffect(view, timerRunning) {
        view.keepScreenOn = timerRunning
        onDispose { view.keepScreenOn = false }
    }

    when (screen) {
        Screen.SHARE -> {
            BackHandler { screen = Screen.MAIN }
            ShareScreen(
                banned = banned,
                onSent = { updateBanned(banned.markSent(it)) },
                onShowBanned = { screen = Screen.BANNED },
                onBack = { screen = Screen.MAIN },
            )
        }
        Screen.BANNED -> {
            BackHandler { screen = Screen.SHARE }
            BannedScreen(
                banned = banned,
                onRestore = { updateBanned(banned.restore(it)) },
                onBack = { screen = Screen.SHARE },
            )
        }
        Screen.OPTIONS -> {
            BackHandler { screen = Screen.MAIN }
            OptionsScreen(
                words = allowed,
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
                timerEnabled = timerEnabled,
                onTimerChange = {
                    timerEnabled = it
                    settings.timer = it
                },
                timerSeconds = timerSeconds,
                onTimerSecondsChange = {
                    timerSeconds = it
                    settings.timerSeconds = it
                },
                onBack = { screen = Screen.MAIN },
            )
        }
        Screen.MAIN -> MainScreen(
            word = current,
            countdown = countdown,
            timeLeft = timeLeft,
            speakWord = speakWord,
            showWord = showWord,
            loading = words == null,
            dictionaryMissing = words?.isEmpty() == true,
            poolSize = pool.size,
            speakerState = speakerState,
            onNext = { drawWord() },
            onRepeat = { repeatWord() },
            onStopTimer = { cancelRound() },
            onBan = { banWord() },
            onInstallVoice = { openVoiceSettings(context) },
            onOptions = {
                cancelRound()
                screen = Screen.OPTIONS
            },
            onShare = {
                cancelRound()
                screen = Screen.SHARE
            },
        )
    }
}
