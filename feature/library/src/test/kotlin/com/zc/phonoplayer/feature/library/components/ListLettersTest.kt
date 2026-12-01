package com.zc.phonoplayer.feature.library.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.Collator
import java.util.Locale

class ListLettersTest {

    /** Sorted the way the library sorts names: by the locale's collator, missing names last. */
    private fun sorted(vararg names: String?): List<String?> =
        names.sortedWith(nullsLast(Collator.getInstance(Locale.ENGLISH)))

    @Test
    fun `the library's order puts digits and symbols first, then A to Z, then other scripts and missing names`() {
        val names = sorted("Zed", "ハルジオン", null, "2.5S", "Émile", "abba", "(Intro)", "Bloom", "夜に駆ける")

        assertEquals(listOf("#", "#", "A", "B", "E", "Z", "…", "…", "…"), names.map(::groupOf))
    }

    @Test
    fun `each letter starts at its first name in the list`() {
        val names = sorted("2.5S", "Abba", "Afterglow", "Bloom", "Émile", "Zed", "ハルジオン", null)

        val letters = ListLetters.of(names)

        fun startOf(label: String) = letters.startOf(letters.letters.indexOfFirst { it.label == label })
        assertEquals(0, startOf("#"))
        assertEquals(1, startOf("A"))
        assertEquals(3, startOf("B"))
        assertEquals(4, startOf("E"))
        assertEquals(5, startOf("Z"))
        assertEquals(6, startOf("…"))
    }

    @Test
    fun `shows every letter A to Z, dimming the ones nothing starts with`() {
        val letters = ListLetters.of(sorted("Abba", "Bloom"))

        assertEquals(('A'..'Z').map(Char::toString), letters.letters.map { it.label })
        assertTrue(letters.letters.first { it.label == "A" }.enabled)
        assertFalse(letters.letters.first { it.label == "C" }.enabled)
        assertNull(letters.startOf(letters.letters.indexOfFirst { it.label == "C" }))
    }

    @Test
    fun `shows the hash and other-scripts groups only when they're used`() {
        val labels = ListLetters.of(sorted("4 Seasons", "Abba", "ハルジオン")).letters.map { it.label }

        assertEquals("#", labels.first())
        assertEquals("…", labels.last())
        assertEquals(28, labels.size)
    }

    @Test
    fun `ignores case, accents and leading spaces`() {
        assertEquals("E", groupOf("  émile"))
        assertEquals("O", groupOf("Ölmez"))
        assertEquals("N", groupOf("ñu"))
    }
}
