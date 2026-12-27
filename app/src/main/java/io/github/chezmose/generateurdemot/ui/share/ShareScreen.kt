package io.github.chezmose.generateurdemot.ui.share

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.chezmose.generateurdemot.AppLinks
import io.github.chezmose.generateurdemot.data.BanReport
import io.github.chezmose.generateurdemot.data.BannedWords

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareScreen(
    banned: BannedWords,
    onSent: (List<String>) -> Unit,
    onShowBanned: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val openRepo = {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(AppLinks.REPO_URL)))
        } catch (_: ActivityNotFoundException) {
            // Aucun navigateur installé : le QR code reste utilisable.
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Partager") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                Icons.Filled.Share,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(56.dp),
            )
            Spacer(Modifier.height(20.dp))
            Text("Partager Générateur de mot", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(8.dp))
            Text(
                "Scanne ce QR code pour obtenir la dernière version de l'app",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(28.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .padding(16.dp),
            ) {
                QrCode(content = AppLinks.REPO_URL, modifier = Modifier.size(220.dp))
            }
            Spacer(Modifier.height(32.dp))
            Column(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = openRepo)
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    "Ou suis ce lien",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    AppLinks.REPO_URL,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    textDecoration = TextDecoration.Underline,
                    textAlign = TextAlign.Center,
                )
            }
            Spacer(Modifier.height(24.dp))
            HorizontalDivider()
            Spacer(Modifier.height(24.dp))
            BannedSection(banned, onSent, onShowBanned)
        }
    }
}

/** Envoi des mots bannis au dictionnaire, par une issue GitHub préremplie ouverte dans le navigateur. */
@Composable
private fun BannedSection(banned: BannedWords, onSent: (List<String>) -> Unit, onShowBanned: () -> Unit) {
    val context = LocalContext.current
    val pending = banned.pending
    // Mots en cours d'envoi : l'app ne peut pas savoir si l'issue a été validée, elle le demande au retour.
    var sending by rememberSaveable { mutableStateOf<ArrayList<String>?>(null) }
    var noBrowser by remember { mutableStateOf(false) }

    Text("Mots bannis", style = MaterialTheme.typography.titleLarge)
    Spacer(Modifier.height(8.dp))
    Text(
        when {
            noBrowser -> "Aucun navigateur n'est installé : impossible d'envoyer la liste."
            banned.words.isEmpty() -> "Aucun mot banni. Quand un mot sort, touche « Bannir ce mot » pour ne plus le voir."
            pending.isEmpty() -> "${banned.words.size} mots bannis, tous envoyés."
            else -> "${banned.words.size} mots bannis, dont ${pending.size} à envoyer. L'envoi propose de les retirer " +
                "du dictionnaire. Il faut un compte GitHub."
        },
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
    Spacer(Modifier.height(12.dp))
    Button(
        enabled = pending.isNotEmpty(),
        onClick = {
            val batch = BanReport.batch(pending)
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(BanReport.url(batch))))
                sending = ArrayList(batch)
            } catch (_: ActivityNotFoundException) {
                noBrowser = true
            }
        },
    ) {
        Text("Envoyer les mots bannis")
    }
    TextButton(onClick = onShowBanned, enabled = banned.words.isNotEmpty()) { Text("Voir la liste") }

    sending?.let { batch ->
        AlertDialog(
            onDismissRequest = { sending = null },
            title = { Text("As-tu validé l'envoi sur GitHub ?") },
            text = {
                val rest = pending.size - batch.size
                Text(
                    "Si oui, ces mots (${batch.size}) ne seront plus renvoyés la prochaine fois." +
                        if (rest > 0) " La liste est longue : il en restera $rest à envoyer ensuite." else "",
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSent(batch)
                        sending = null
                    },
                ) { Text("Oui, envoyé") }
            },
            dismissButton = { TextButton(onClick = { sending = null }) { Text("Non") } },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ShareScreenPreview() {
    MaterialTheme {
        ShareScreen(banned = BannedWords(setOf("chat")), onSent = {}, onShowBanned = {}, onBack = {})
    }
}
