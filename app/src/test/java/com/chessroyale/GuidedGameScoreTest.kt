package com.chessroyale

import com.chessroyale.engine.UCIParser
import org.junit.Assert.*
import org.junit.Test
import kotlin.math.abs

/**
 * Test 6 — Логика оценки хода сенсея из GuidedGameViewModel.
 * Функция scoreToDouble() и classifyMove() вынесены для тестирования.
 */
class GuidedGameScoreTest {

    // Зеркало scoreToDouble() из GuidedGameViewModel
    private fun scoreToDouble(score: UCIParser.Score): Double = when (score) {
        is UCIParser.Score.Cp   -> score.centipawns / 100.0
        is UCIParser.Score.Mate -> if (score.movesTo > 0) 100.0 else -100.0
    }

    // Зеркало classifyMove() из GuidedGameViewModel
    private fun classifyMove(
        playerUci: String,
        bestMove: String,
        bestEval: Double,
        afterEval: Double
    ): String {
        val evalLoss = abs(bestEval - (-afterEval))
        return when {
            playerUci == bestMove -> "excellent"
            evalLoss < 0.1        -> "good"
            evalLoss < 0.3        -> "acceptable"
            evalLoss < 0.7        -> "inaccuracy"
            else                  -> "mistake"
        }
    }

    // ── scoreToDouble ─────────────────────────────────────────────────────────

    @Test
    fun `scoreToDouble converts centipawns correctly`() {
        assertEquals(0.42,  scoreToDouble(UCIParser.Score.Cp(42)),  0.001)
        assertEquals(-1.5,  scoreToDouble(UCIParser.Score.Cp(-150)), 0.001)
        assertEquals(0.0,   scoreToDouble(UCIParser.Score.Cp(0)),    0.001)
    }

    @Test
    fun `scoreToDouble mate positive is +100`() {
        assertEquals(100.0, scoreToDouble(UCIParser.Score.Mate(3)), 0.001)
        assertEquals(100.0, scoreToDouble(UCIParser.Score.Mate(1)), 0.001)
    }

    @Test
    fun `scoreToDouble mate negative is -100`() {
        assertEquals(-100.0, scoreToDouble(UCIParser.Score.Mate(-2)), 0.001)
    }

    // ── classifyMove ──────────────────────────────────────────────────────────

    @Test
    fun `best move played returns excellent`() {
        assertEquals("excellent", classifyMove("e2e4", "e2e4", 0.5, -0.5))
    }

    @Test
    fun `small eval loss returns good`() {
        assertEquals("good", classifyMove("d2d4", "e2e4", 0.5, -0.45))
    }

    @Test
    fun `medium eval loss returns acceptable`() {
        assertEquals("acceptable", classifyMove("d2d4", "e2e4", 0.5, -0.25))
    }

    @Test
    fun `larger eval loss returns inaccuracy`() {
        assertEquals("inaccuracy", classifyMove("d2d4", "e2e4", 0.5, -0.1))
    }

    @Test
    fun `blunder returns mistake`() {
        assertEquals("mistake", classifyMove("d2d4", "e2e4", 1.5, 0.5))
    }

    @Test
    fun `exact best move overrides eval comparison`() {
        // Even if eval difference would be "mistake", exact move match = excellent
        assertEquals("excellent", classifyMove("e2e4", "e2e4", 2.0, -5.0))
    }
}
