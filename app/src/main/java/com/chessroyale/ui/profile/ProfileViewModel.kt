package com.chessroyale.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ProfileViewModel — профиль игрока.
 * Загружает данные с FastAPI backend (GET /profile/{userId}).
 * Статистика: рейтинг, W/D/L, история рейтинга для LineChart.
 */
@HiltViewModel
class ProfileViewModel @Inject constructor() : ViewModel() {

    data class GameStats(
        val wins: Int   = 0,
        val draws: Int  = 0,
        val losses: Int = 0
    )

    data class ProfileState(
        val username: String       = "",
        val rating: Int            = 1200,
        val stats: GameStats       = GameStats(),
        val ratingHistory: List<Int> = emptyList(),
        val gamesPlayed: Int       = 0,
        val isLoading: Boolean     = false,
        val error: String?         = null
    )

    private val _profileState = MutableStateFlow(ProfileState())
    val profileState: StateFlow<ProfileState> = _profileState.asStateFlow()

    init { loadProfile() }

    fun loadProfile() {
        viewModelScope.launch {
            _profileState.update { it.copy(isLoading = true) }
            // TODO: retrofit.getProfile(userId) → _profileState
            _profileState.value = ProfileState(
                username      = "Player",
                rating        = 1450,
                stats         = GameStats(wins = 23, draws = 7, losses = 15),
                ratingHistory = listOf(1200, 1230, 1210, 1280, 1300, 1340, 1380, 1420, 1450),
                gamesPlayed   = 45,
                isLoading     = false
            )
        }
    }

    fun logout() {
        // TODO: очистить токен, navigate to LoginFragment
        _profileState.value = ProfileState()
    }
}
