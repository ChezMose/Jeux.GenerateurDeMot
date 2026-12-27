package io.github.chezmose.generateurdemot.data

import java.net.URLEncoder

/** Mots que le joueur ne veut plus voir. [sent] : ceux déjà signalés au dictionnaire. */
data class BannedWords(val words: Set<String> = emptySet(), val sent: Set<String> = emptySet()) {
    /** Mots bannis pas encore envoyés, par ordre alphabétique. */
    val pending: List<String> get() = (words - sent).sorted()

    fun ban(word: String) = copy(words = words + word)

    /** Rétablit le mot. S'il est banni à nouveau plus tard, il sera à nouveau envoyé. */
    fun restore(word: String) = BannedWords(words - word, sent - word)

    fun markSent(list: Collection<String>) = copy(sent = sent + list.filter { it in words })

    fun removeFrom(list: List<Word>): List<Word> = if (words.isEmpty()) list else list.filter { it.text !in words }
}

/**
 * Envoi des mots bannis : une issue GitHub préremplie sur Jeux.Dictionnaire. Un workflow de ce dépôt
 * (`mots-bannis.yml`) la lit et crée la PR qui supprime les mots. Il reconnaît le début du titre et les
 * lignes « - mot » : ne pas changer ce format d'un seul côté.
 */
object BanReport {
    const val TITLE = "Mots bannis"
    private const val NEW_ISSUE = "https://github.com/ChezMose/Jeux.Dictionnaire/issues/new"

    /** GitHub refuse les adresses trop longues (environ 8000 caractères). */
    const val MAX_URL = 6_000

    /** Les premiers mots qui tiennent dans un envoi. Les suivants partent à l'envoi d'après. */
    fun batch(pending: List<String>): List<String> {
        var length = url(emptyList()).length
        return pending.takeWhile { word ->
            length += encode("- $word\n").length
            length <= MAX_URL
        }
    }

    fun url(words: List<String>): String {
        val list = words.joinToString("") { "- $it\n" }
        val body = "Ces mots ne sont pas considérés comme de bons mots pour le dictionnaire, à supprimer :\n\n" +
            "$list\nEnvoyé depuis l'app Générateur de mot."
        // Le nombre de mots est laissé hors du titre : la PR l'indique.
        return "$NEW_ISSUE?title=${encode(TITLE)}&body=${encode(body)}"
    }

    private fun encode(text: String): String = URLEncoder.encode(text, "UTF-8").replace("+", "%20")
}
