package io.github.chezmose.generateurdemot.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.URLDecoder

class BannedWordsTest {

    private fun word(text: String) = Word(text, WordType.NOM, 4, "Animaux", true, Frequency.COURANT)

    @Test
    fun bannedWordsLeaveTheList() {
        val banned = BannedWords().ban("chat")
        assertEquals(listOf(word("chien")), banned.removeFrom(listOf(word("chat"), word("chien"))))
    }

    @Test
    fun onlyNewWordsArePending() {
        val banned = BannedWords().ban("chat").markSent(listOf("chat")).ban("âne")
        assertEquals(listOf("âne"), banned.pending)
        assertEquals(setOf("chat", "âne"), banned.words)
    }

    @Test
    fun aRestoredWordIsForgottenThenSentAgain() {
        val restored = BannedWords().ban("chat").markSent(listOf("chat")).restore("chat")
        assertEquals(BannedWords(), restored)
        assertEquals(listOf("chat"), restored.ban("chat").pending)
    }

    @Test
    fun reportListsOneWordPerLine() {
        val url = BanReport.url(listOf("arc-en-ciel", "salle de bain", "abîmé"))
        val body = URLDecoder.decode(url.substringAfter("&body="), "UTF-8")
        val lines = body.lines().filter { it.startsWith("- ") }.map { it.removePrefix("- ") }
        assertEquals(listOf("arc-en-ciel", "salle de bain", "abîmé"), lines)
        assertTrue(url.contains("?title=Mots%20bannis&"))
    }

    @Test
    fun longListsAreSplitWithoutLosingWords() {
        var banned = (1..1000).fold(BannedWords()) { all, n -> all.ban("mot éphémère $n") }
        var sends = 0
        while (banned.pending.isNotEmpty()) {
            val batch = BanReport.batch(banned.pending)
            assertTrue(batch.isNotEmpty())
            assertTrue(BanReport.url(batch).length <= BanReport.MAX_URL)
            banned = banned.markSent(batch)
            sends++
        }
        assertEquals(1000, banned.sent.size)
        assertTrue(sends > 1)
    }
}
