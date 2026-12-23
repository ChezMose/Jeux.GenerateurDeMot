package io.github.chezmose.generateurdemot.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.chezmose.generateurdemot.data.Ages
import io.github.chezmose.generateurdemot.data.Dictionary
import io.github.chezmose.generateurdemot.data.Frequency
import io.github.chezmose.generateurdemot.data.RoundTimer
import io.github.chezmose.generateurdemot.data.Word
import io.github.chezmose.generateurdemot.data.WordFilter
import io.github.chezmose.generateurdemot.data.WordType
import kotlinx.coroutines.launch

/** Pages des options, dans l'ordre des onglets. */
private enum class OptionsPage(val title: String) { WORDS("Mots"), GAME("Jeu") }

/**
 * Options, en deux pages : « Mots » (quels mots peuvent sortir) et « Jeu » (comment le mot est donné).
 * On passe de l'une à l'autre par les onglets ou en balayant. Chaque changement est appliqué et mémorisé
 * tout de suite.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OptionsScreen(
    words: List<Word>,
    filter: WordFilter,
    onFilterChange: (WordFilter) -> Unit,
    speakWord: Boolean,
    onSpeakWordChange: (Boolean) -> Unit,
    showWord: Boolean,
    onShowWordChange: (Boolean) -> Unit,
    countdownEnabled: Boolean,
    onCountdownChange: (Boolean) -> Unit,
    timerEnabled: Boolean,
    onTimerChange: (Boolean) -> Unit,
    timerSeconds: Int,
    onTimerSecondsChange: (Int) -> Unit,
    onBack: () -> Unit,
) {
    val pagerState = rememberPagerState { OptionsPage.entries.size }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Options") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                },
                actions = {
                    // Ne remet à zéro que le choix des mots : absent de la page « Jeu ».
                    if (pagerState.currentPage == OptionsPage.WORDS.ordinal) {
                        TextButton(onClick = { onFilterChange(WordFilter()) }) { Text("Réinitialiser") }
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            TabRow(selectedTabIndex = pagerState.currentPage) {
                OptionsPage.entries.forEach { page ->
                    Tab(
                        selected = pagerState.currentPage == page.ordinal,
                        onClick = { scope.launch { pagerState.animateScrollToPage(page.ordinal) } },
                        text = { Text(page.title) },
                    )
                }
            }
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) { index ->
                when (OptionsPage.entries[index]) {
                    OptionsPage.WORDS -> WordsPage(words, filter, onFilterChange)
                    OptionsPage.GAME -> GamePage(
                        speakWord = speakWord,
                        onSpeakWordChange = onSpeakWordChange,
                        showWord = showWord,
                        onShowWordChange = onShowWordChange,
                        countdownEnabled = countdownEnabled,
                        onCountdownChange = onCountdownChange,
                        timerEnabled = timerEnabled,
                        onTimerChange = onTimerChange,
                        timerSeconds = timerSeconds,
                        onTimerSecondsChange = onTimerSecondsChange,
                    )
                }
            }
        }
    }
}

/** Page « Jeu » : comment le mot tiré est donné aux joueurs. */
@Composable
private fun GamePage(
    speakWord: Boolean,
    onSpeakWordChange: (Boolean) -> Unit,
    showWord: Boolean,
    onShowWordChange: (Boolean) -> Unit,
    countdownEnabled: Boolean,
    onCountdownChange: (Boolean) -> Unit,
    timerEnabled: Boolean,
    onTimerChange: (Boolean) -> Unit,
    timerSeconds: Int,
    onTimerSecondsChange: (Int) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
    ) {
        item {
            SwitchRow(
                title = "Prononcer le mot",
                subtitle = "Désactivé, le mot n'est jamais lu à voix haute.",
                checked = speakWord,
                onCheckedChange = onSpeakWordChange,
            )
        }
        item {
            SwitchRow(
                title = "Afficher le mot",
                subtitle = "Désactivé, le mot reste caché à l'écran.",
                checked = showWord,
                onCheckedChange = onShowWordChange,
            )
        }
        item {
            SwitchRow(
                title = "Délai",
                subtitle = "Trois bips avant le mot : celui qui appuie a le temps de prendre son stylo.",
                checked = countdownEnabled,
                onCheckedChange = onCountdownChange,
            )
        }
        item {
            SwitchRow(
                title = "Timer",
                subtitle = "Démarre une fois le mot prononcé. Un bip à 10 secondes de la fin, puis un par seconde " +
                    "sur les 5 dernières, et un bip strident à la fin.",
                checked = timerEnabled,
                onCheckedChange = onTimerChange,
            )
        }
        if (timerEnabled) {
            item { DurationRow(timerSeconds, onTimerSecondsChange) }
        }
    }
}

/** Page « Mots » : tout ce qui sélectionne les mots qu'on peut tirer. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WordsPage(words: List<Word>, filter: WordFilter, onFilterChange: (WordFilter) -> Unit) {
    val count = remember(words, filter) { filter.select(words).size }
    val categories = remember(words) { Dictionary.categories(words) }
    // Mots de chaque catégorie qui passent les autres options : ce que la cocher ajouterait.
    val perCategory = remember(words, filter) {
        filter.copy(excludedCategories = emptySet()).select(words).groupingBy { it.category }.eachCount()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
    ) {
        item {
            Text(
                "$count mots correspondent",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }

        item { Section("Âge maximum") }
        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Ages.levels.forEach { age ->
                    FilterChip(
                        selected = filter.maxAge == age,
                        onClick = { onFilterChange(filter.copy(maxAge = age)) },
                        label = { Text(if (age >= 14) "14+ (adultes)" else "$age ans") },
                    )
                }
            }
        }

        item { Section("Fréquence") }
        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Frequency.entries.forEach { frequency ->
                    FilterChip(
                        selected = frequency in filter.frequencies,
                        onClick = { onFilterChange(filter.copy(frequencies = filter.frequencies.toggle(frequency))) },
                        label = { Text(frequency.label.replaceFirstChar { it.uppercase() }) },
                    )
                }
            }
        }

        item { Section("Types de mots") }
        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WordType.entries.forEach { type ->
                    FilterChip(
                        selected = type in filter.types,
                        onClick = { onFilterChange(filter.copy(types = filter.types.toggle(type))) },
                        label = { Text(type.plural) },
                    )
                }
            }
        }

        item { Section("Autres filtres") }
        item {
            SwitchRow(
                title = "Seulement des mots concrets",
                subtitle = "Des choses qui se dessinent ou se miment facilement.",
                checked = filter.concreteOnly,
                onCheckedChange = { onFilterChange(filter.copy(concreteOnly = it)) },
            )
        }
        item {
            SwitchRow(
                title = "Écarter les mots grossiers",
                subtitle = "Dans toutes les catégories : mots vulgaires, insultes et jurons.",
                checked = filter.excludeCoarse,
                onCheckedChange = { onFilterChange(filter.copy(excludeCoarse = it)) },
            )
        }
        item {
            SwitchRow(
                title = "Autoriser les homophones",
                subtitle = "Des mots qui se prononcent comme un autre (chant / champ, verre / vert) : ambigus à l'oral.",
                checked = filter.allowHomophones,
                onCheckedChange = { onFilterChange(filter.copy(allowHomophones = it)) },
            )
        }

        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Section("Catégories", modifier = Modifier.weight(1f))
                TextButton(onClick = { onFilterChange(filter.copy(excludedCategories = emptySet())) }) {
                    Text("Toutes")
                }
                TextButton(onClick = { onFilterChange(filter.copy(excludedCategories = categories.toSet())) }) {
                    Text("Aucune")
                }
            }
        }
        items(categories, key = { it }) { category ->
            val included = category !in filter.excludedCategories
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onFilterChange(filter.copy(excludedCategories = filter.excludedCategories.toggle(category)))
                    },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(checked = included, onCheckedChange = null, modifier = Modifier.padding(12.dp))
                Text(category, modifier = Modifier.weight(1f))
                Text(
                    "${perCategory[category] ?: 0}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

private fun <T> Set<T>.toggle(value: T): Set<T> = if (value in this) this - value else this + value

@Composable
private fun Section(title: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Spacer(Modifier.height(16.dp))
        HorizontalDivider()
        Spacer(Modifier.height(12.dp))
        Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun SwitchRow(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = null)
    }
}

/** Durée du timer, réglée avec les boutons − et +. */
@Composable
private fun DurationRow(seconds: Int, onChange: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("Durée du timer", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        FilledTonalIconButton(
            onClick = { onChange(RoundTimer.shorter(seconds)) },
            enabled = seconds > RoundTimer.MIN,
            modifier = Modifier.semantics { contentDescription = "Raccourcir" },
        ) {
            Text("−", style = MaterialTheme.typography.titleLarge)
        }
        Text(
            RoundTimer.format(seconds),
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(80.dp),
        )
        FilledTonalIconButton(
            onClick = { onChange(RoundTimer.longer(seconds)) },
            enabled = seconds < RoundTimer.MAX,
            modifier = Modifier.semantics { contentDescription = "Allonger" },
        ) {
            Text("+", style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun OptionsScreenPreview() {
    WordTheme {
        OptionsScreen(
            words = listOf(Word("chat", WordType.NOM, 4, "Animaux", true, Frequency.TRES_COURANT)),
            filter = WordFilter(),
            onFilterChange = {},
            speakWord = true,
            onSpeakWordChange = {},
            showWord = true,
            onShowWordChange = {},
            countdownEnabled = false,
            onCountdownChange = {},
            timerEnabled = true,
            onTimerChange = {},
            timerSeconds = RoundTimer.DEFAULT,
            onTimerSecondsChange = {},
            onBack = {},
        )
    }
}
