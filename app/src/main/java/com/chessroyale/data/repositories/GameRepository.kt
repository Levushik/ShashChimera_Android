package com.chessroyale.data.repositories

import com.chessroyale.api.ChessRoyaleApi
import com.chessroyale.data.models.GameDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * GameRepository — сохранение и загрузка истории партий с FastAPI backend.
 */
@Singleton
class GameRepository @Inject constructor(
    private val api: ChessRoyaleApi
) {
    suspend fun getGames(userId: String, page: Int = 0): Result<List<GameDto>> =
        withContext(Dispatchers.IO) {
            runCatching { api.getGames(userId, page) }
        }

    suspend fun saveGame(userId: String, pgn: String, result: String, opponent: String): Result<GameDto> =
        withContext(Dispatchers.IO) {
            runCatching {
                api.saveGame(userId, GameDto(pgn = pgn, result = result, opponent = opponent))
            }
        }
}
