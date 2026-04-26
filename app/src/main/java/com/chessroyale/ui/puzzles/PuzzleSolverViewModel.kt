package com.chessroyale.ui.puzzles

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chessroyale.engine.DualEngineController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * PuzzleSolverViewModel — решение тактических задач.
 * TODO: загружать задачи с FastAPI backend (GET /puzzles).
 * Текущая реализация: набор демо-задач.
 */
@HiltViewModel
class PuzzleSolverViewModel @Inject constructor(
    private val engines: DualEngineController
) : ViewModel() {

    data class PuzzleState(
        val fen: String       = "",
        val puzzleIndex: Int  = 0,
        val rating: Int       = 1200,
        val solution: String  = "",
        val feedback: String  = "",
        val solved: Boolean   = false,
        val skipped: Boolean  = false
    )

    private data class Puzzle(val fen: String, val solution: String, val rating: Int)

    private val demoPuzzles = listOf(
        Puzzle("r2q1rk1/ppp2ppp/2np1n2/2b1p1B1/2B1P1b1/2NP1N2/PPP2PPP/R2Q1RK1 w - - 0 1", "d1d2", 1100),
        Puzzle("r1bqk2r/pppp1ppp/2n2n2/2b1p3/4P3/3P1N2/PPP2PPP/RNBQKB1R w KQkq - 2 5", "f3e5", 1300),
        Puzzle("6k1/5ppp/8/8/8/8/5PPP/R5K1 w - - 0 1", "a1a8", 900),
        Puzzle("r3k2r/ppp2ppp/2n1bn2/3pp1B1/3PP1b1/2N1BN2/PPP2PPP/R3K2R w KQkq - 4 8", "g5f6", 1500),
        Puzzle("8/8/4k3/8/4K3/8/4P3/8 w - - 0 1", "e4d5", 800)
    )

    private val _puzzleState = MutableStateFlow(PuzzleState())
    val puzzleState: StateFlow<PuzzleState> = _puzzleState.asStateFlow()

    private var currentIndex = 0

    init { loadPuzzle(0) }

    private fun loadPuzzle(index: Int) {
        currentIndex = index % demoPuzzles.size
        val p = demoPuzzles[currentIndex]
        _puzzleState.value = PuzzleState(
            fen         = p.fen,
            puzzleIndex = currentIndex,
            rating      = p.rating,
            solution    = p.solution
        )
    }

    fun onMove(uci: String) {
        val state = _puzzleState.value
        if (state.solved || state.skipped) return
        val feedback = if (uci == state.solution) "Correct!" else "Wrong. Try again."
        _puzzleState.update { it.copy(feedback = feedback, solved = uci == state.solution) }
    }

    fun loadNext() = loadPuzzle(currentIndex + 1)
    fun skip() = _puzzleState.update { it.copy(feedback = "Skipped. Answer: ${it.solution}", skipped = true) }
}
