package com.chessroyale.data.models

import com.google.gson.annotations.SerializedName

// ── Auth ─────────────────────────────────────────────────────────────────────

data class LoginRequest(
    val username: String,
    val password: String
)

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class AuthResponse(
    @SerializedName("access_token")  val accessToken: String,
    @SerializedName("refresh_token") val refreshToken: String,
    @SerializedName("user_id")       val userId: String,
    val username: String
)

// ── Profile ───────────────────────────────────────────────────────────────────

data class ProfileDto(
    @SerializedName("user_id")  val userId: String,
    val username: String,
    val rating: Int,
    val wins: Int,
    val draws: Int,
    val losses: Int,
    @SerializedName("rating_history") val ratingHistory: List<Int> = emptyList(),
    @SerializedName("games_played")   val gamesPlayed: Int = 0
)

// ── Games ─────────────────────────────────────────────────────────────────────

data class GameDto(
    val id: String = "",
    val pgn: String,
    val result: String,
    val opponent: String,
    @SerializedName("played_at") val playedAt: String = "",
    @SerializedName("white_rating") val whiteRating: Int = 0,
    @SerializedName("black_rating") val blackRating: Int = 0
)

// ── Puzzles ───────────────────────────────────────────────────────────────────

data class PuzzleDto(
    val id: String,
    val fen: String,
    val solution: String,
    val rating: Int,
    val title: String = ""
)

// ── Arenas ────────────────────────────────────────────────────────────────────

data class ArenaDto(
    val id: String,
    val name: String,
    @SerializedName("time_control") val timeControl: String,
    val participants: Int,
    val status: String = "active"
)

data class LeaderboardEntryDto(
    val rank: Int,
    val username: String,
    val score: Int,
    val rating: Int
)

// ── Achievements ──────────────────────────────────────────────────────────────

data class AchievementDto(
    val id: String,
    val title: String,
    val description: String,
    val unlocked: Boolean,
    @SerializedName("unlocked_at") val unlockedAt: String? = null
)

// ── Engine Analysis ───────────────────────────────────────────────────────────

data class AnalysisRequestDto(
    val fen: String,
    val depth: Int = 25,
    val multipv: Int = 1
)

data class AnalysisLineDto(
    val moves: List<String>,
    val evaluation: Float,
    val depth: Int
)

data class AnalysisResponseDto(
    val evaluation: Float,
    @SerializedName("best_move") val bestMove: String,
    val lines: List<AnalysisLineDto> = emptyList(),
    @SerializedName("mate_in") val mateIn: Int? = null
)
