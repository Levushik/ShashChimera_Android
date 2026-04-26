package com.chessroyale.api

import com.chessroyale.data.models.*
import retrofit2.http.*

/**
 * ChessRoyaleApi — Retrofit интерфейс для FastAPI backend.
 * Базовый URL задаётся в ApiClient.
 * Все endpoints соответствуют backend/main.py роутерам.
 */
interface ChessRoyaleApi {

    // ── Auth ────────────────────────────────────────────────────────────────

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): AuthResponse

    @POST("auth/refresh")
    suspend fun refreshToken(@Header("Authorization") bearerToken: String): AuthResponse

    // ── Profile ─────────────────────────────────────────────────────────────

    @GET("profile/{userId}")
    suspend fun getProfile(@Path("userId") userId: String): ProfileDto

    @PUT("profile/{userId}")
    suspend fun updateProfile(
        @Path("userId") userId: String,
        @Body dto: ProfileDto
    ): ProfileDto

    // ── Games ───────────────────────────────────────────────────────────────

    @GET("games/{userId}")
    suspend fun getGames(
        @Path("userId") userId: String,
        @Query("page") page: Int = 0,
        @Query("limit") limit: Int = 20
    ): List<GameDto>

    @POST("games/{userId}")
    suspend fun saveGame(
        @Path("userId") userId: String,
        @Body game: GameDto
    ): GameDto

    // ── Puzzles ─────────────────────────────────────────────────────────────

    @GET("puzzles/daily")
    suspend fun getDailyPuzzle(): PuzzleDto

    @GET("puzzles")
    suspend fun getPuzzles(
        @Query("difficulty") difficulty: Int = 1,
        @Query("count") count: Int = 10
    ): List<PuzzleDto>

    // ── Arenas ──────────────────────────────────────────────────────────────

    @GET("arenas")
    suspend fun getArenas(): List<ArenaDto>

    @GET("arenas/{arenaId}/leaderboard")
    suspend fun getLeaderboard(@Path("arenaId") arenaId: String): List<LeaderboardEntryDto>

    // ── Achievements ─────────────────────────────────────────────────────────

    @GET("achievements/{userId}")
    suspend fun getAchievements(@Path("userId") userId: String): List<AchievementDto>

    // ── Engine Analysis ─────────────────────────────────────────────────────

    @POST("api/analysis/position")
    suspend fun analyzePosition(@Body req: AnalysisRequestDto): AnalysisResponseDto
}
