package com.chessroyale

import com.chessroyale.ui.analysis.moveFromSan
import com.github.bhlangonijr.chesslib.Board
import org.junit.Assert.*
import org.junit.Test

class SanParserTest {

    @Test
    fun `pawn push e4 resolves from starting position`() {
        val board = Board()
        val move = board.moveFromSan("e4")
        assertNotNull(move)
        assertEquals("E2", move!!.from.name)
        assertEquals("E4", move.to.name)
    }

    @Test
    fun `knight move Nf3 resolves`() {
        val board = Board()
        val move = board.moveFromSan("Nf3")
        assertNotNull(move)
        assertEquals("F3", move!!.to.name)
    }

    @Test
    fun `check suffix stripped and move still found`() {
        val board = Board()
        // 1. e4 e5 2. Bc4 Nc6 3. Qh5 — Qh5 is legal and gives check
        listOf("e4","e5","Bc4","Nc6").forEach { san ->
            val m = board.moveFromSan(san)!!
            board.doMove(m)
        }
        val move = board.moveFromSan("Qh5+")
        assertNotNull(move)
        assertEquals("H5", move!!.to.name)
    }

    @Test
    fun `kingside castling O-O resolves`() {
        // Setup: e4 e5 Nf3 Nc6 Bc4 Bc5 — then O-O should be legal
        val board = Board()
        listOf("e4","e5","Nf3","Nc6","Bc4","Bc5").forEach { san ->
            board.doMove(board.moveFromSan(san)!!)
        }
        val move = board.moveFromSan("O-O")
        assertNotNull(move)
        assertEquals("G1", move!!.to.name)
    }

    @Test
    fun `queenside castling O-O-O resolves`() {
        val board = Board()
        // Open queenside: d4 d5 Nc3 Nc6 Bf4 Bf5 Qd2
        listOf("d4","d5","Nc3","Nc6","Bf4","Bf5","Qd2").forEach { san ->
            board.doMove(board.moveFromSan(san)!!)
        }
        val move = board.moveFromSan("O-O-O")
        assertNotNull(move)
        assertEquals("C1", move!!.to.name)
    }

    @Test
    fun `file disambiguation Rae1 resolves correctly`() {
        // FEN: Ra1, Rf1, Ke1 — both rooks can go to e1
        val board = Board()
        board.loadFromFen("4k3/8/8/8/8/8/8/R3KR2 w - - 0 1")
        val move = board.moveFromSan("Rae1")
        assertNotNull(move)
        assertEquals("A1", move!!.from.name)
        assertEquals("E1", move.to.name)
    }

    @Test
    fun `unknown token returns null`() {
        val board = Board()
        assertNull(board.moveFromSan("Zz9"))
    }

    @Test
    fun `full game sequence parses all moves`() {
        val board = Board()
        val sans = listOf("e4","e5","Nf3","Nc6","Bc4","Bc5","O-O","Nf6","d3","d6")
        var count = 0
        for (san in sans) {
            val m = board.moveFromSan(san)
            assertNotNull("Failed to parse: $san", m)
            board.doMove(m!!)
            count++
        }
        assertEquals(10, count)
    }
}
