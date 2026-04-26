package com.chessroyale.ui.puzzles

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chessroyale.engine.DualEngineController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * DailyChallengeViewModel — ежедневное задание.
 * TODO: загружать задачу дня с FastAPI backend (GET /puzzles/daily).
 * Текущая реализация: статическая демо-задача.
 */
@HiltViewModel
class DailyChallengeViewModel @Inject constructor(
    private val engines: DualEngineController
) : ViewModel() {

    data class ChallengeState(
        val fen: String      = "",
        val title: String    = "",
        val solution: String = "",  // UCI
        val feedback: String = "",
        val hint: String     = "",
        val solved: Boolean  = false
    )

    private val _challengeState = MutableStateFlow(ChallengeState())
    val challengeState: StateFlow<ChallengeState> = _challengeState.asStateFlow()

    init {
        loadDailyChallenge()
    }

    private fun loadDailyChallenge() {
        // Демо-задача: мат в 1 (Qxh7#)
        _challengeState.value = ChallengeState(
            fen      = "r1bqk2r/pppp1Qpp/2n2n2/2b1p3/2B1P3/8/PPPP1PPP/RNB1K1NR b KQkq - 0 5",
            title    = "Daily Challenge — Mate in 1",
            solution = "e8f7"
        )
        // TODO: retrofit.getDailyPuzzle() → _challengeState.value = ...
    }

    fun onMove(uci: String) {
        val state = _challengeState.value
        if (state.solved) return
        val feedback = if (uci == state.solution) {
            "Correct! Puzzle solved!"
        } else {
            "Wrong move. Try again."
        }
        _challengeState.update { it.copy(feedback = feedback, solved = uci == state.solution) }
    }

    fun requestHint() {
        viewModelScope.launch {
            var hint = ""
            engines.senseiBridge.analyze(_challengeState.value.fen, depth = 10)
            engines.senseiBridge.analysisFlow.take(1).collect { info ->
                hint = info.pv.firstOrNull() ?: ""
            }
            _challengeState.update { it.copy(hint = if (hint.isNotEmpty()) "Hint: $hint" else "") }
        }
    }
}
