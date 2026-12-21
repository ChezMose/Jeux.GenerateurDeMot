package io.github.chezmose.generateurdemot.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WordFilterTest {

    private fun word(
        text: String = "chat",
        type: WordType = WordType.NOM,
        age: Int = 4,
        category: String = "Animaux",
        concrete: Boolean = true,
        frequency: Frequency = Frequency.TRES_COURANT,
        tags: List<String> = emptyList(),
        homophones: Boolean = false,
    ) = Word(text, type, age, category, concrete, frequency, tags, homophones)

    @Test
    fun defaultsMatchTheSpecification() {
        val filter = WordFilter()
        assertEquals(12, filter.maxAge)
        assertEquals(setOf(Frequency.TRES_COURANT, Frequency.COURANT), filter.frequencies)
        assertEquals(WordType.entries.toSet(), filter.types)
        assertEquals(setOf(Dictionary.CATEGORY_COARSE), filter.excludedCategories)
        assertFalse(filter.allowHomophones)
    }

    @Test
    fun excludesHomophonesUnlessAllowed() {
        val champ = word(text = "champ", homophones = true)
        assertFalse(WordFilter().accepts(champ))
        assertTrue(WordFilter(allowHomophones = true).accepts(champ))
        assertTrue(WordFilter().accepts(word(homophones = false)))
    }

    @Test
    fun filtersByAge() {
        val filter = WordFilter(maxAge = 8)
        assertTrue(filter.accepts(word(age = 8)))
        assertFalse(filter.accepts(word(age = 10)))
    }

    @Test
    fun filtersByFrequency() {
        assertFalse(WordFilter().accepts(word(frequency = Frequency.MOINS_COURANT)))
        assertTrue(WordFilter().accepts(word(frequency = Frequency.COURANT)))
    }

    @Test
    fun filtersByTypeAndCategory() {
        val filter = WordFilter(types = setOf(WordType.VERBE), excludedCategories = setOf("Animaux"))
        assertFalse(filter.accepts(word(type = WordType.NOM, category = "Sports")))
        assertFalse(filter.accepts(word(type = WordType.VERBE, category = "Animaux")))
        assertTrue(filter.accepts(word(type = WordType.VERBE, category = "Sports")))
    }

    @Test
    fun excludesCoarseCategoryByDefault() {
        assertFalse(WordFilter(maxAge = 14).accepts(word(category = Dictionary.CATEGORY_COARSE)))
    }

    @Test
    fun excludesCoarseTagsInOtherCategories() {
        val coarse = word(age = 14, category = "Corps et santé", tags = listOf("vulgaire (verbe)", "plusieurs sens"))
        assertFalse(WordFilter(maxAge = 14).accepts(coarse))
        assertTrue(WordFilter(maxAge = 14, excludeCoarse = false).accepts(coarse))
        assertTrue(WordFilter().accepts(word(tags = listOf("plusieurs sens"))))
    }

    @Test
    fun concreteOnly() {
        val filter = WordFilter(concreteOnly = true)
        assertTrue(filter.accepts(word(concrete = true)))
        assertFalse(filter.accepts(word(concrete = false)))
    }
}
