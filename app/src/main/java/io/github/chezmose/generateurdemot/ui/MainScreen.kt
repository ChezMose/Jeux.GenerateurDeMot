package io.github.chezmose.generateurdemot.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.chezmose.generateurdemot.data.Frequency
import io.github.chezmose.generateurdemot.data.RoundTimer
import io.github.chezmose.generateurdemot.data.Word
import io.github.chezmose.generateurdemot.data.WordType
import io.github.chezmose.generateurdemot.speech.Speaker

/**
 * Écran principal : le mot tiré, lu à voix haute, et le bouton « Nouveau mot ».
 * Toucher le mot (ou « Réécouter ») le relit, sauf si l'option « Prononcer le mot » est désactivée : le mot
 * n'est alors jamais lu. Avec l'option Délai, un compte à rebours (3, 2, 1) précède le mot, caché jusque-là.
 * Avec l'option Timer, le temps restant s'affiche au-dessus du mot une fois celui-ci lu.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    word: Word?,
    countdown: Int?,
    timeLeft: Int?,
    speakWord: Boolean,
    showWord: Boolean,
    loading: Boolean,
    dictionaryMissing: Boolean,
    poolSize: Int,
    speakerState: Speaker.State,
    onNext: () -> Unit,
    onRepeat: () -> Unit,
    onStopTimer: () -> Unit,
    onBan: () -> Unit,
    onInstallVoice: () -> Unit,
    onOptions: () -> Unit,
    onShare: () -> Unit,
) {
    var askingBan by remember(word) { mutableStateOf(false) }
    if (askingBan && word != null) {
        BanDialog(
            word = word,
            showWord = showWord,
            onConfirm = {
                askingBan = false
                onBan()
            },
            onDismiss = { askingBan = false },
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Générateur de mot") },
                actions = {
                    TextButton(onClick = onOptions) {
                        Icon(Icons.Filled.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Options")
                    }
                    TextButton(onClick = onShare) {
                        Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Partager")
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (speakWord) VoiceWarning(speakerState, onInstallVoice)
            if (timeLeft != null) TimeLeft(timeLeft, onStopTimer)

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    loading -> CircularProgressIndicator()
                    dictionaryMissing -> Message("La liste de mots est absente de cette version de l'app.")
                    poolSize == 0 -> Message("Aucun mot ne correspond aux options.\nÉlargis-les dans « Options ».")
                    countdown != null -> Countdown(countdown)
                    word == null -> Message("Touche « Nouveau mot » pour tirer un mot au hasard.")
                    else -> WordCard(word, speakWord, showWord, onRepeat)
                }
            }

            // Actions secondaires, sur le mot affiché.
            val wordGiven = word != null && countdown == null
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (speakWord) {
                    SecondaryButton(
                        text = "Réécouter",
                        icon = Icons.Filled.PlayArrow,
                        enabled = wordGiven && speakerState == Speaker.State.READY,
                        onClick = onRepeat,
                        modifier = Modifier.weight(1f),
                    )
                }
                SecondaryButton(
                    text = "Bannir ce mot",
                    icon = Icons.Filled.Close,
                    enabled = wordGiven,
                    onClick = { askingBan = true },
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = onNext,
                enabled = poolSize > 0,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp),
            ) {
                Text("Nouveau mot", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                if (loading) " " else "$poolSize mots possibles avec ces options",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun Message(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun Countdown(value: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("$value", fontSize = 120.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text(
            "Prépare-toi…",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Temps restant au timer, avec un bouton pour l'arrêter quand le mot est trouvé avant la fin. */
@Composable
private fun TimeLeft(seconds: Int, onStop: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            if (seconds > 0) RoundTimer.format(seconds) else "Temps écoulé !",
            fontSize = if (seconds > 0) 64.sp else 36.sp,
            fontWeight = FontWeight.Bold,
            color = if (seconds > 10) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
        )
        if (seconds > 0) {
            TextButton(onClick = onStop) { Text("Arrêter le timer") }
        }
    }
}

/** Taille du mot selon sa longueur, pour qu'un mot composé tienne sur l'écran. */
private fun wordFontSize(text: String) = when {
    text.length <= 10 -> 56.sp
    text.length <= 16 -> 44.sp
    text.length <= 24 -> 34.sp
    else -> 28.sp
}

@Composable
private fun WordCard(word: Word, speakWord: Boolean, showWord: Boolean, onRepeat: () -> Unit) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = speakWord, onClickLabel = "Réécouter", onClick = onRepeat)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (showWord) {
            Text(
                word.text,
                fontSize = wordFontSize(word.text),
                lineHeight = wordFontSize(word.text) * 1.1f,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "${word.type.label} · ${word.category}",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        } else {
            Text("• • •", fontSize = 56.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            Text(
                if (speakWord) {
                    "Mot caché : touche pour le réécouter"
                } else {
                    "Le mot n'est ni affiché ni prononcé.\nActive l'un des deux dans « Options », page « Jeu »."
                },
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** Bouton d'action secondaire, plus discret que « Nouveau mot ». */
@Composable
private fun SecondaryButton(
    text: String,
    icon: ImageVector,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        contentPadding = PaddingValues(horizontal = 8.dp),
        modifier = modifier.height(56.dp),
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(6.dp))
        Text(text, maxLines = 1)
    }
}

/** Demande confirmation avant de bannir. Un mot caché n'est pas révélé par la question. */
@Composable
private fun BanDialog(word: Word, showWord: Boolean, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (showWord) "Bannir « ${word.text} » ?" else "Bannir ce mot ?") },
        text = { Text("Il ne sortira plus jamais. Tu peux le rétablir dans « Partager », puis « Voir la liste ».") },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text("Bannir", color = MaterialTheme.colorScheme.error) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } },
    )
}

/** Prévient quand la voix ne peut pas parler, et propose d'installer la voix française. */
@Composable
private fun VoiceWarning(state: Speaker.State, onInstallVoice: () -> Unit) {
    val text = when (state) {
        Speaker.State.MISSING_FRENCH -> "La voix française n'est pas installée sur ce téléphone."
        Speaker.State.UNAVAILABLE -> "Aucune synthèse vocale n'est disponible sur ce téléphone : les mots s'affichent sans être lus."
        else -> return
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
                Spacer(Modifier.width(8.dp))
                Text(text, color = MaterialTheme.colorScheme.onErrorContainer)
            }
            if (state == Speaker.State.MISSING_FRENCH) {
                TextButton(onClick = onInstallVoice, modifier = Modifier.align(Alignment.End)) {
                    Text("Installer la voix")
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MainScreenPreview() {
    WordTheme {
        MainScreen(
            word = Word("arc-en-ciel", WordType.NOM, 4, "Nature et paysages", true, Frequency.COURANT),
            countdown = null,
            timeLeft = 42,
            speakWord = true,
            showWord = true,
            loading = false,
            dictionaryMissing = false,
            poolSize = 3120,
            speakerState = Speaker.State.READY,
            onNext = {},
            onRepeat = {},
            onStopTimer = {},
            onBan = {},
            onInstallVoice = {},
            onOptions = {},
            onShare = {},
        )
    }
}
