package io.github.chezmose.generateurdemot.data

import android.content.Context
import androidx.core.content.edit

/** Options de tirage et de jeu, mémorisées sur le téléphone d'une partie à l'autre. */
class FilterSettings(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    var filter: WordFilter
        get() {
            val default = WordFilter()
            if (!prefs.contains(KEY_MAX_AGE)) return default
            return WordFilter(
                maxAge = prefs.getInt(KEY_MAX_AGE, default.maxAge),
                frequencies = prefs.getStringSet(KEY_FREQUENCIES, null)
                    ?.mapNotNull { name -> Frequency.entries.firstOrNull { it.name == name } }?.toSet()
                    ?: default.frequencies,
                types = prefs.getStringSet(KEY_TYPES, null)
                    ?.mapNotNull { name -> WordType.entries.firstOrNull { it.name == name } }?.toSet()
                    ?: default.types,
                excludedCategories = prefs.getStringSet(KEY_EXCLUDED_CATEGORIES, null)?.toSet()
                    ?: default.excludedCategories,
                concreteOnly = prefs.getBoolean(KEY_CONCRETE_ONLY, default.concreteOnly),
                excludeCoarse = prefs.getBoolean(KEY_EXCLUDE_COARSE, default.excludeCoarse),
                allowHomophones = prefs.getBoolean(KEY_ALLOW_HOMOPHONES, default.allowHomophones),
            )
        }
        set(value) = prefs.edit {
            putInt(KEY_MAX_AGE, value.maxAge)
            // Les noms des constantes des enums sont mémorisés : ne pas les renommer.
            putStringSet(KEY_FREQUENCIES, value.frequencies.map { it.name }.toSet())
            putStringSet(KEY_TYPES, value.types.map { it.name }.toSet())
            putStringSet(KEY_EXCLUDED_CATEGORIES, value.excludedCategories)
            putBoolean(KEY_CONCRETE_ONLY, value.concreteOnly)
            putBoolean(KEY_EXCLUDE_COARSE, value.excludeCoarse)
            putBoolean(KEY_ALLOW_HOMOPHONES, value.allowHomophones)
        }

    /** Prononcer le mot à voix haute, ou seulement l'afficher. */
    var speakWord: Boolean
        get() = prefs.getBoolean(KEY_SPEAK_WORD, true)
        set(value) = prefs.edit { putBoolean(KEY_SPEAK_WORD, value) }

    /** Afficher le mot à l'écran, ou seulement l'entendre. */
    var showWord: Boolean
        get() = prefs.getBoolean(KEY_SHOW_WORD, true)
        set(value) = prefs.edit { putBoolean(KEY_SHOW_WORD, value) }

    /** Trois bips avant de donner le mot, pour laisser à celui qui a appuyé le temps de se préparer. */
    var countdown: Boolean
        get() = prefs.getBoolean(KEY_COUNTDOWN, false)
        set(value) = prefs.edit { putBoolean(KEY_COUNTDOWN, value) }

    /** Timer lancé une fois le mot donné. */
    var timer: Boolean
        get() = prefs.getBoolean(KEY_TIMER, false)
        set(value) = prefs.edit { putBoolean(KEY_TIMER, value) }

    /** Durée du timer, en secondes. */
    var timerSeconds: Int
        get() = prefs.getInt(KEY_TIMER_SECONDS, RoundTimer.DEFAULT)
        set(value) = prefs.edit { putInt(KEY_TIMER_SECONDS, value) }

    /** Mots bannis par le joueur, gardés sur le téléphone. */
    var banned: BannedWords
        get() = BannedWords(
            words = prefs.getStringSet(KEY_BANNED, null)?.toSet().orEmpty(),
            sent = prefs.getStringSet(KEY_BANNED_SENT, null)?.toSet().orEmpty(),
        )
        set(value) = prefs.edit {
            putStringSet(KEY_BANNED, value.words)
            putStringSet(KEY_BANNED_SENT, value.sent)
        }

    private companion object {
        const val KEY_MAX_AGE = "max_age"
        const val KEY_FREQUENCIES = "frequencies"
        const val KEY_TYPES = "types"
        const val KEY_EXCLUDED_CATEGORIES = "excluded_categories"
        const val KEY_CONCRETE_ONLY = "concrete_only"
        const val KEY_EXCLUDE_COARSE = "exclude_coarse"
        const val KEY_ALLOW_HOMOPHONES = "allow_homophones"
        const val KEY_SPEAK_WORD = "speak_word"
        const val KEY_SHOW_WORD = "show_word"
        const val KEY_COUNTDOWN = "countdown"
        const val KEY_TIMER = "timer"
        const val KEY_BANNED = "banned_words"
        const val KEY_BANNED_SENT = "banned_words_sent"
        const val KEY_TIMER_SECONDS = "timer_seconds"
    }
}
