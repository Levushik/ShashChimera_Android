package com.chessroyale.ui.puzzles

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ArenasViewModel — список активных арен.
 * TODO: загружать с FastAPI backend (GET /arenas).
 */
@HiltViewModel
class ArenasViewModel @Inject constructor() : ViewModel() {

    data class Arena(
        val id: String,
        val name: String,
        val timeControl: String,
        val participants: Int
    )

    data class ArenasState(
        val arenas: List<Arena> = emptyList(),
        val isLoading: Boolean  = false,
        val error: String?      = null
    )

    private val _arenasState = MutableStateFlow(ArenasState())
    val arenasState: StateFlow<ArenasState> = _arenasState.asStateFlow()

    init { loadArenas() }

    fun loadArenas() {
        viewModelScope.launch {
            _arenasState.update { it.copy(isLoading = true) }
            // TODO: retrofit.getArenas() → _arenasState
            _arenasState.value = ArenasState(
                arenas = listOf(
                    Arena("1", "Bullet Arena", "1+0", 42),
                    Arena("2", "Blitz Arena",  "3+2", 128),
                    Arena("3", "Rapid Arena",  "10+0", 56),
                    Arena("4", "Classical",    "30+0", 12)
                ),
                isLoading = false
            )
        }
    }
}
