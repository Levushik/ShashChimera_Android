package com.chessroyale.data.repositories

import com.chessroyale.api.ChessRoyaleApi
import com.chessroyale.data.models.PuzzleDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * PuzzleRepository — получение задач и ежедневного задания с FastAPI backend.
 */
@Singleton
class PuzzleRepository @Inject constructor(
    private val api: ChessRoyaleApi
) {
    suspend fun getDailyPuzzle(): Result<PuzzleDto> = withContext(Dispatchers.IO) {
        runCatching { api.getDailyPuzzle() }
    }

    suspend fun getPuzzles(difficulty: Int = 1, count: Int = 10): Result<List<PuzzleDto>> =
        withContext(Dispatchers.IO) {
            runCatching { api.getPuzzles(difficulty, count) }
        }
}
