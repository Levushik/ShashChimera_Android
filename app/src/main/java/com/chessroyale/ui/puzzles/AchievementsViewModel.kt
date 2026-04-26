package com.chessroyale.ui.puzzles

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * AchievementsViewModel — достижения игрока.
 * TODO: загружать с FastAPI backend (GET /achievements/{userId}).
 */
@HiltViewModel
class AchievementsViewModel @Inject constructor() : ViewModel() {

    data class Achievement(
        val id: String,
        val title: String,
        val description: String,
        val unlocked: Boolean
    )

    data class AchievementsState(
        val achievements: List<Achievement> = emptyList(),
        val isLoading: Boolean = false
    )

    private val _achievementsState = MutableStateFlow(AchievementsState())
    val achievementsState: StateFlow<AchievementsState> = _achievementsState.asStateFlow()

    init { loadAchievements() }

    fun loadAchievements() {
        viewModelScope.launch {
            // TODO: retrofit.getAchievements(userId) → _achievementsState
            _achievementsState.value = AchievementsState(
                achievements = listOf(
                    Achievement("first_win",    "First Win",       "Win your first game",          true),
                    Achievement("10_games",     "Veteran",         "Play 10 games",                true),
                    Achievement("puzzle_100",   "Puzzle Master",   "Solve 100 puzzles",            false),
                    Achievement("arena_win",    "Arena Champion",  "Win an arena",                 false),
                    Achievement("sensei_grad",  "Sensei Graduate", "Complete all sensei training", false)
                )
            )
        }
    }
}
