package io.github.chezmose.generateurdemot.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test
import kotlin.random.Random

class WordPickerTest {

    private val pool = (1..20).map { Word("mot$it", WordType.NOM, 4, "Animaux", true, Frequency.COURANT) }

    @Test
    fun emptyPoolGivesNothing() {
        assertNull(WordPicker().next(emptyList()))
    }

    @Test
    fun everyWordComesOutOnceBeforeAnyRepeat() {
        val picker = WordPicker(Random(42))
        val drawn = (1..pool.size).map { picker.next(pool) }
        assertEquals(pool.toSet(), drawn.toSet())
    }

    @Test
    fun neverTheSameWordTwiceInARow() {
        val picker = WordPicker(Random(7))
        var previous = picker.next(pool)
        repeat(500) {
            val next = picker.next(pool)
            assertNotEquals(previous, next)
            previous = next
        }
    }

    @Test
    fun changingThePoolStartsAFreshPile() {
        val picker = WordPicker(Random(1))
        picker.next(pool)
        val smaller = pool.take(3)
        val drawn = (1..3).map { picker.next(smaller) }
        assertEquals(smaller.toSet(), drawn.toSet())
    }
}
