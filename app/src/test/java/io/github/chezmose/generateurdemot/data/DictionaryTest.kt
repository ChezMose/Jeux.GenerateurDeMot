package io.github.chezmose.generateurdemot.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File

class DictionaryTest {

    private val sample = """
        # Dictionnaire de mots pour les jeux

        3 mots français.

        | Mot | Type | Âge min | Catégorie | Concret | Fréquence | Curation | Homophones |
        |---|---|---|---|---|---|---|---|
        | arc-en-ciel | nom | 4 | Nature et paysages | oui | courant |  | non |
        | boucher | homographe | 6 | Métiers | oui | courant | plusieurs sens | non |
        | merde | nom | 14+ | Familier et grossier | non | courant | vulgaire | non |
        | champ | nom | 4 | Nature et paysages | oui | courant |  | oui |
    """.trimIndent()

    @Test
    fun parsesEveryWordLine() {
        val words = Dictionary.parse(sample)
        assertEquals(listOf("arc-en-ciel", "boucher", "merde", "champ"), words.map { it.text })
    }

    @Test
    fun parsesAllColumns() {
        val word = Dictionary.parse(sample)[1]
        assertEquals(WordType.HOMOGRAPHE, word.type)
        assertEquals(6, word.minAge)
        assertEquals("Métiers", word.category)
        assertTrue(word.concrete)
        assertEquals(Frequency.COURANT, word.frequency)
        assertEquals(listOf("plusieurs sens"), word.tags)
    }

    @Test
    fun readsHomophonesColumn() {
        val words = Dictionary.parse(sample)
        assertTrue(words.single { it.text == "champ" }.hasHomophones)
        assertFalse(words.single { it.text == "boucher" }.hasHomophones)
    }

    @Test
    fun oldFormatWithoutHomophonesColumnStillParses() {
        val word = Dictionary.parseLine("| chat | nom | 4 | Animaux | oui | très courant |  |")
        assertEquals("chat", word?.text)
        assertFalse(word!!.hasHomophones)
    }

    @Test
    fun readsAdultAgeAs14() {
        assertEquals(14, Dictionary.parse(sample)[2].minAge)
    }

    @Test
    fun ignoresHeaderSeparatorAndUnknownValues() {
        assertNull(Dictionary.parseLine("| Mot | Type | Âge min | Catégorie | Concret | Fréquence | Curation |"))
        assertNull(Dictionary.parseLine("|---|---|---|---|---|---|---|"))
        assertNull(Dictionary.parseLine("| chat | pronom | 4 | Animaux | oui | courant |  |"))
        assertNull(Dictionary.parseLine("Du texte"))
    }

    @Test
    fun putsCoarseCategoryLast() {
        val categories = Dictionary.categories(Dictionary.parse(sample))
        assertEquals(listOf("Métiers", "Nature et paysages", "Familier et grossier"), categories)
    }

    /** La vraie liste, téléchargée par GitHub Actions avant les tests. Ignoré si elle est absente. */
    @Test
    fun realDictionaryIsReadable() {
        val file = File("src/main/assets/mots.md")
        assumeTrue("mots.md absent", file.exists())
        val lines = file.readLines().count { it.startsWith("| ") } - 1 // moins l'en-tête
        val words = Dictionary.parse(file.readText())
        assertEquals("Toutes les lignes du tableau doivent être lues", lines, words.size)
        assertTrue(words.size > 2000)
        assertTrue(Dictionary.CATEGORY_COARSE in Dictionary.categories(words))
        assertTrue("Les options par défaut doivent laisser des mots", WordFilter().select(words).size > 1000)
        assertTrue("La colonne Homophones doit être lue", words.any { it.hasHomophones })
    }
}
