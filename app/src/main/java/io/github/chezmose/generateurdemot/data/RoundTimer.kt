package io.github.chezmose.generateurdemot.data

/** Règles du timer de jeu : durées possibles, bips et affichage. Toutes les durées sont en secondes. */
object RoundTimer {
    const val DEFAULT = 60
    const val MIN = 10
    const val MAX = 600

    /** Au-delà de 2 minutes, la durée se règle par pas de 30 secondes au lieu de 10. */
    private const val LONG = 120

    fun longer(seconds: Int): Int = (seconds + if (seconds >= LONG) 30 else 10).coerceAtMost(MAX)

    fun shorter(seconds: Int): Int = (seconds - if (seconds > LONG) 30 else 10).coerceAtLeast(MIN)

    /** Un bip quand il reste 10 secondes, puis un par seconde sur les 5 dernières. */
    fun beepsAt(secondsLeft: Int): Boolean = secondsLeft == 10 || secondsLeft in 1..5

    /** 65 → « 1:05 ». */
    fun format(seconds: Int): String = "${seconds / 60}:${(seconds % 60).toString().padStart(2, '0')}"
}
