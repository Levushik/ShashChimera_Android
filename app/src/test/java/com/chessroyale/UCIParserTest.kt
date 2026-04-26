package com.chessroyale

import com.chessroyale.engine.UCIParser
import org.junit.Assert.*
import org.junit.Test

/**
 * Test 1 — UCIParser: парсинг info-строк и bestmove от UCI-движка.
 */
class UCIParserTest {

    // ── parseInfo ─────────────────────────────────────────────────────────────

    @Test
    fun `parseInfo returns InfoLine with correct depth and score`() {
        val line = "info depth 15 seldepth 20 score cp 42 nodes 123456 pv e2e4 e7e5"
        val info = UCIParser.parseInfo(line)

        assertNotNull(info)
        assertEquals(15, info!!.depth)
        assertEquals(20, info.seldepth)
        assertTrue(info.score is UCIParser.Score.Cp)
        assertEquals(42, (info.score as UCIParser.Score.Cp).centipawns)
        assertEquals(listOf("e2e4", "e7e5"), info.pv)
    }

    @Test
    fun `parseInfo handles mate score`() {
        val line = "info depth 5 score mate 3 nodes 100 pv d1h5"
        val info = UCIParser.parseInfo(line)

        assertNotNull(info)
        assertTrue(info!!.score is UCIParser.Score.Mate)
        assertEquals(3, (info.score as UCIParser.Score.Mate).movesTo)
    }

    @Test
    fun `parseInfo returns null for non-info line`() {
        assertNull(UCIParser.parseInfo("bestmove e2e4 ponder e7e5"))
        assertNull(UCIParser.parseInfo("uciok"))
        assertNull(UCIParser.parseInfo("readyok"))
    }

    @Test
    fun `parseInfo returns null when depth or score missing`() {
        // No score field
        assertNull(UCIParser.parseInfo("info depth 10 nodes 500"))
        // No depth field
        assertNull(UCIParser.parseInfo("info score cp 30 nodes 500"))
    }

    // ── parseBestMove ─────────────────────────────────────────────────────────

    @Test
    fun `parseBestMove returns move and ponder`() {
        val bm = UCIParser.parseBestMove("bestmove e2e4 ponder e7e5")

        assertNotNull(bm)
        assertEquals("e2e4", bm!!.move)
        assertEquals("e7e5", bm.ponder)
    }

    @Test
    fun `parseBestMove returns null for none`() {
        assertNull(UCIParser.parseBestMove("bestmove (none)"))
        assertNull(UCIParser.parseBestMove("info depth 10 score cp 0"))
    }

    @Test
    fun `parseBestMove handles no ponder`() {
        val bm = UCIParser.parseBestMove("bestmove d1h5")
        assertNotNull(bm)
        assertEquals("d1h5", bm!!.move)
        assertNull(bm.ponder)
    }

    // ── isInfo / isBestMove predicates ────────────────────────────────────────

    @Test
    fun `isInfo matches only valid info lines`() {
        assertTrue(UCIParser.isInfo("info depth 10 score cp 5 pv e2e4"))
        assertFalse(UCIParser.isInfo("info string some text"))   // no depth+score
        assertFalse(UCIParser.isInfo("bestmove e2e4"))
    }

    // ── parseOption ───────────────────────────────────────────────────────────

    @Test
    fun `parseOption parses spin option`() {
        val opt = UCIParser.parseOption("option name Hash type spin default 16 min 1 max 512")

        assertNotNull(opt)
        assertEquals("Hash", opt!!.name)
        assertEquals("spin", opt.type)
        assertEquals("16", opt.default)
        assertEquals(1, opt.min)
        assertEquals(512, opt.max)
    }

    @Test
    fun `parseOption returns null for non-option line`() {
        assertNull(UCIParser.parseOption("uciok"))
    }

    // ── multipv ──────────────────────────────────────────────────────────────

    @Test
    fun `parseInfo captures multipv field`() {
        val line = "info depth 18 score cp -15 multipv 2 nodes 9000 pv d7d5"
        val info = UCIParser.parseInfo(line)

        assertNotNull(info)
        assertEquals(2, info!!.multipv)
    }

    // ── wdl ──────────────────────────────────────────────────────────────────

    @Test
    fun `parseInfo captures wdl triple`() {
        val line = "info depth 20 score cp 30 wdl 450 300 250 nodes 50000 pv e2e4"
        val info = UCIParser.parseInfo(line)

        assertNotNull(info)
        assertNotNull(info!!.wdl)
        assertEquals(Triple(450, 300, 250), info.wdl)
    }
}
