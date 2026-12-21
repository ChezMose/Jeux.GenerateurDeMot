package io.github.chezmose.generateurdemot.data

/**
 * Options de tirage. Valeurs par défaut : mots courants et très courants, 12 ans et moins,
 * toutes les catégories sauf « Familier et grossier », sans les mots qui ont des homophones.
 *
 * Les catégories sont mémorisées en négatif (celles qu'on exclut) : une catégorie ajoutée plus tard
 * au dictionnaire est donc incluse d'office.
 */
data class WordFilter(
    val maxAge: Int = 12,
    val frequencies: Set<Frequency> = setOf(Frequency.TRES_COURANT, Frequency.COURANT),
    val types: Set<WordType> = WordType.entries.toSet(),
    val excludedCategories: Set<String> = setOf(Dictionary.CATEGORY_COARSE),
    /** Seulement les mots faciles à dessiner ou à mimer. */
    val concreteOnly: Boolean = false,
    /** Écarte aussi, dans toutes les catégories, les mots étiquetés vulgaire, insulte ou juron. */
    val excludeCoarse: Boolean = true,
    /** Garde les mots qui se prononcent comme un autre (chant / champ). Désactivé par défaut. */
    val allowHomophones: Boolean = false,
) {
    fun accepts(word: Word): Boolean =
        word.minAge <= maxAge &&
            word.frequency in frequencies &&
            word.type in types &&
            word.category !in excludedCategories &&
            (!concreteOnly || word.concrete) &&
            (!excludeCoarse || word.tags.none(::isCoarseTag)) &&
            (allowHomophones || !word.hasHomophones)

    fun select(words: List<Word>): List<Word> = words.filter(::accepts)

    companion object {
        private val COARSE_TAGS = listOf("vulgaire", "insulte", "juron")

        // « vulgaire (verbe) » compte aussi.
        fun isCoarseTag(tag: String): Boolean = COARSE_TAGS.any { tag.lowercase().startsWith(it) }
    }
}
