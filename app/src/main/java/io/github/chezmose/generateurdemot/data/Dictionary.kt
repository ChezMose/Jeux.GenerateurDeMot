package io.github.chezmose.generateurdemot.data

/**
 * Lecture du tableau Markdown `mots.md` de ChezMose/Jeux.Dictionnaire, copié dans les assets de l'app
 * au moment de la compilation.
 *
 * Colonnes attendues, dans cet ordre : Mot | Type | Âge min | Catégorie | Concret | Fréquence | Curation | Homophones.
 * La colonne Homophones est facultative (absente des anciennes versions du dictionnaire : « non »).
 * Les lignes illisibles (en-tête, séparateur, valeur inconnue) sont ignorées : une évolution du dictionnaire
 * ne doit pas empêcher l'app de démarrer.
 */
object Dictionary {
    /** Catégorie des mots familiers et grossiers, exclue par défaut. */
    const val CATEGORY_COARSE = "Familier et grossier"

    fun parse(markdown: String): List<Word> = markdown.lineSequence().mapNotNull(::parseLine).toList()

    fun parseLine(line: String): Word? {
        val trimmed = line.trim()
        if (!trimmed.startsWith("|")) return null
        val cells = trimmed.removePrefix("|").removeSuffix("|").split("|").map { it.trim() }
        if (cells.size < 6) return null
        val text = cells[0].takeIf { it.isNotEmpty() } ?: return null
        val type = WordType.fromLabel(cells[1]) ?: return null
        val age = Ages.parse(cells[2]) ?: return null
        val category = cells[3].takeIf { it.isNotEmpty() } ?: return null
        val concrete = when (cells[4].lowercase()) {
            "oui" -> true
            "non" -> false
            else -> return null
        }
        val frequency = Frequency.fromLabel(cells[5]) ?: return null
        val tags = cells.getOrNull(6).orEmpty().split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val hasHomophones = cells.getOrNull(7)?.lowercase() == "oui"
        return Word(text, type, age, category, concrete, frequency, tags, hasHomophones)
    }

    /** Catégories présentes, dans l'ordre alphabétique (la catégorie grossière en dernier). */
    fun categories(words: List<Word>): List<String> =
        words.map { it.category }.distinct().sortedWith(compareBy({ it == CATEGORY_COARSE }, { it }))
}
