package io.github.chezmose.generateurdemot.data

import kotlin.random.Random

/**
 * Tirage au hasard sans répétition : chaque mot de la sélection sort une fois avant qu'un mot ne revienne,
 * comme une pioche qu'on mélange à nouveau quand elle est vide. Changer d'options repart d'une pioche neuve.
 */
class WordPicker(private val random: Random = Random.Default) {
    private var source: List<Word> = emptyList()
    private val pile = ArrayDeque<Word>()
    private var last: Word? = null

    fun next(pool: List<Word>): Word? {
        if (pool.isEmpty()) return null
        if (pool != source) {
            source = pool
            pile.clear()
        }
        if (pile.isEmpty()) {
            pile.addAll(pool.shuffled(random))
            // Pas deux fois de suite le même mot quand on remélange la pioche.
            if (pile.size > 1 && pile.first() == last) pile.addLast(pile.removeFirst())
        }
        return pile.removeFirst().also { last = it }
    }

    /** Retire un mot banni sans repartir d'une pioche neuve : les mots déjà sortis ne reviennent pas. */
    fun remove(word: Word) {
        source = source - word
        pile.remove(word)
    }

    /** Nombre de mots qui restent avant que la pioche ne soit remélangée. */
    val remaining: Int get() = pile.size
}
