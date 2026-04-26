package com.chessroyale

import com.chessroyale.data.models.*
import org.junit.Assert.*
import org.junit.Test

/**
 * Test 7 — ApiModels: data class equality, defaults, и сериализация-совместимые поля.
 * Критично: если поля переименуют, Gson перестанет десериализовывать ответы backend.
 */
class ApiModelsTest {

    // ── GameDto ───────────────────────────────────────────────────────────────

    @Test
    fun `GameDto has correct default values`() {
        val dto = GameDto(pgn = "1. e4 e5", result = "1-0", opponent = "Bot")
        assertEquals("", dto.id)
        assertEquals("", dto.playedAt)
        assertEquals(0, dto.whiteRating)
        assertEquals(0, dto.blackRating)
    }

    @Test
    fun `GameDto equality works on content`() {
        val a = GameDto(pgn = "1. d4", result = "0-1", opponent = "X")
        val b = GameDto(pgn = "1. d4", result = "0-1", opponent = "X")
        assertEquals(a, b)
    }

    // ── ProfileDto ────────────────────────────────────────────────────────────

    @Test
    fun `ProfileDto ratingHistory defaults to empty list`() {
        val p = ProfileDto(userId = "u1", username = "Alice", rating = 1500,
            wins = 10, draws = 2, losses = 5)
        assertTrue(p.ratingHistory.isEmpty())
        assertEquals(0, p.gamesPlayed)
    }

    @Test
    fun `ProfileDto stores wins draws losses correctly`() {
        val p = ProfileDto("u2", "Bob", 1200, wins = 3, draws = 1, losses = 7)
        assertEquals(3, p.wins)
        assertEquals(1, p.draws)
        assertEquals(7, p.losses)
    }

    // ── PuzzleDto ─────────────────────────────────────────────────────────────

    @Test
    fun `PuzzleDto title defaults to empty string`() {
        val puzzle = PuzzleDto(id = "p1", fen = "rnbqkbnr/8/8/8/8/8/8/RNBQKBNR w", solution = "e2e4", rating = 1500)
        assertEquals("", puzzle.title)
    }

    // ── ArenaDto ──────────────────────────────────────────────────────────────

    @Test
    fun `ArenaDto status defaults to active`() {
        val arena = ArenaDto(id = "a1", name = "Bronze", timeControl = "3+0", participants = 10)
        assertEquals("active", arena.status)
    }

    // ── AchievementDto ────────────────────────────────────────────────────────

    @Test
    fun `AchievementDto unlockedAt nullable`() {
        val locked   = AchievementDto("ach1", "First Win", "Win your first game", unlocked = false)
        val unlocked = AchievementDto("ach2", "Pro",        "Reach 2000",          unlocked = true,  unlockedAt = "2026-04-12")
        assertNull(locked.unlockedAt)
        assertEquals("2026-04-12", unlocked.unlockedAt)
    }

    // ── AuthResponse ──────────────────────────────────────────────────────────

    @Test
    fun `AuthResponse stores all token fields`() {
        val auth = AuthResponse(
            accessToken  = "eyJ...",
            refreshToken = "eyR...",
            userId       = "uid123",
            username     = "player1"
        )
        assertEquals("eyJ...",  auth.accessToken)
        assertEquals("eyR...",  auth.refreshToken)
        assertEquals("uid123",  auth.userId)
        assertEquals("player1", auth.username)
    }
}
