package io.github.chezmose.generateurdemot.ui.share

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.chezmose.generateurdemot.data.BannedWords

/** Liste des mots bannis, avec un bouton pour rétablir chacun. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BannedScreen(banned: BannedWords, onRestore: (String) -> Unit, onBack: () -> Unit) {
    val words = remember(banned) { banned.words.sorted() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Mots bannis") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
        ) {
            if (words.isEmpty()) {
                item { Text("Aucun mot banni.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
            items(words, key = { it }) { word ->
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(word, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            if (word in banned.sent) "Envoyé" else "Pas encore envoyé",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    TextButton(onClick = { onRestore(word) }) { Text("Rétablir") }
                }
            }
        }
    }
}
