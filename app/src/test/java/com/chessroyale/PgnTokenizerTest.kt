package com.chessroyale

import org.junit.Assert.*
import org.junit.Test

/**
 * Test 2 — PGN tokenizer logic из ImportViewModel.
 * Вынесена в отдельный объект для тестирования без ViewModel/coroutines.
 */
class PgnTokenizerTest {

    /** Та же логика очистки, что в ImportViewModel.importPgn(). */
    private fun tokenize(pgn: String): List<String> {
        val movesText = pgn.lines()
            .filter { !it.startsWith("[") && it.isNotBlank() }
            .joinToString(" ")
            .replace(Regex("\\{[^}]*\\}"), "")
            .replace(Regex("\\d+\\.{1,3}"), "")
            .replace(Regex("\\$\\d+"), "")
            .trim()
        return movesText.split(Regex("\\s+"))
            .filter { it.isNotBlank() && it !in listOf("1-0", "0-1", "1/2-1/2", "*") }
    }

    @Test
    fun `strips PGN headers`() {
        val pgn = """
            [Event "Test"]
            [White "Player1"]

            1. e4 e5 2. Nf3 Nc6 1-0
        """.trimIndent()
        val tokens = tokenize(pgn)
        assertFalse(tokens.any { it.startsWith("[") })
        assertTrue(tokens.contains("e4"))
        assertTrue(tokens.contains("Nf3"))
    }

    @Test
    fun `strips move numbers`() {
        val pgn = "1. e4 e5 2. d4 d5 3... Nf3"
        val tokens = tokenize(pgn)
        assertFalse(tokens.any { it.matches(Regex("\\d+\\..*")) })
        assertEquals(listOf("e4", "e5", "d4", "d5", "Nf3"), tokens)
    }

    @Test
    fun `strips inline comments`() {
        val pgn = "1. e4 {Best by test} e5 2. Nf3"
        val tokens = tokenize(pgn)
        assertFalse(tokens.any { it.contains("{") || it.contains("}") })
        assertEquals(listOf("e4", "e5", "Nf3"), tokens)
    }

    @Test
    fun `strips NAG annotations`() {
        val pgn = "1. e4 \$1 e5 \$2 2. Nf3 \$10"
        val tokens = tokenize(pgn)
        assertFalse(tokens.any { it.startsWith("$") })
        assertEquals(listOf("e4", "e5", "Nf3"), tokens)
    }

    @Test
    fun `strips result tokens`() {
        val tokens1 = tokenize("1. e4 e5 1-0")
        val tokens2 = tokenize("1. e4 e5 0-1")
        val tokens3 = tokenize("1. d4 d5 1/2-1/2")
        val tokens4 = tokenize("1. e4 *")

        assertFalse(tokens1.contains("1-0"))
        assertFalse(tokens2.contains("0-1"))
        assertFalse(tokens3.contains("1/2-1/2"))
        assertFalse(tokens4.contains("*"))
    }

    @Test
    fun `empty pgn produces empty token list`() {
        assertEquals(emptyList<String>(), tokenize(""))
        assertEquals(emptyList<String>(), tokenize("[Event \"Empty\"]\n\n*"))
    }

    @Test
    fun `real game snippet tokenizes correctly`() {
        val pgn = """
            [Event "Kasparov - Deep Blue"]

            1. e4 c5 2. Nf3 d6 3. d4 cxd4 4. Nxd4 Nf6 5. Nc3 a6 1-0
        """.trimIndent()
        val tokens = tokenize(pgn)
        assertEquals(listOf("e4","c5","Nf3","d6","d4","cxd4","Nxd4","Nf6","Nc3","a6"), tokens)
    }
}
