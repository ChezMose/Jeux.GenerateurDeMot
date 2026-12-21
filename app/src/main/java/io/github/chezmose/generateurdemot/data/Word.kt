package io.github.chezmose.generateurdemot.data

/** Nature du mot, telle qu'écrite dans la colonne « Type » du dictionnaire. */
enum class WordType(val label: String, val plural: String) {
    NOM("nom", "Noms"),
    ADJECTIF("adjectif", "Adjectifs"),
    VERBE("verbe", "Verbes"),
    HOMOGRAPHE("homographe", "Homographes");

    companion object {
        fun fromLabel(label: String): WordType? = entries.firstOrNull { it.label == label.trim().lowercase() }
    }
}

/** Fréquence d'usage, telle qu'écrite dans la colonne « Fréquence » du dictionnaire. */
enum class Frequency(val label: String) {
    TRES_COURANT("très courant"),
    COURANT("courant"),
    MOINS_COURANT("moins courant"),
    RARE("rare");

    companion object {
        fun fromLabel(label: String): Frequency? = entries.firstOrNull { it.label == label.trim().lowercase() }
    }
}

/** Paliers d'âge du dictionnaire. 14 s'écrit « 14+ » : il regroupe aussi les mots réservés aux adultes. */
object Ages {
    val levels = listOf(4, 6, 8, 10, 12, 14)

    fun label(age: Int): String = if (age >= 14) "14+" else "$age"

    fun parse(text: String): Int? = text.trim().removeSuffix("+").toIntOrNull()
}

/** Une ligne du dictionnaire ChezMose/Jeux.Dictionnaire. */
data class Word(
    val text: String,
    val type: WordType,
    val minAge: Int,
    val category: String,
    val concrete: Boolean,
    val frequency: Frequency,
    /** Étiquettes de la colonne « Curation » : « plusieurs sens », « vulgaire », « sensible »… */
    val tags: List<String> = emptyList(),
    /** Se prononce comme un autre mot (chant / champ) : ambigu quand on l'entend sans le voir. */
    val hasHomophones: Boolean = false,
)
