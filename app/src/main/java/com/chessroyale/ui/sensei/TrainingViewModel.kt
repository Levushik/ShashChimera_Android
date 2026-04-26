package com.chessroyale.ui.sensei

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chessroyale.engine.DualEngineController
import com.chessroyale.engine.UCIParser
import com.github.bhlangonijr.chesslib.Board
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * TrainingViewModel — тренировка позиций под руководством Alexander.
 * Загружает позицию по FEN, студент ищет лучший ход.
 * Портирует логику evaluate_student_move() из backend/engine/alexander_wrapper.py.
 */
@HiltViewModel
class TrainingViewModel @Inject constructor(
    private val engines: DualEngineController
) : ViewModel() {

    data class TrainingState(
        val fen: String         = "",
        val taskDescription: String = "",
        val feedback: String    = "",
        val bestMove: String    = "",
        val solved: Boolean     = false,
        val attempts: Int       = 0
    )

    private val _trainingState = MutableStateFlow(TrainingState())
    val trainingState: StateFlow<TrainingState> = _trainingState.asStateFlow()

    // Предустановленные тренировочные позиции
    private val positions = listOf(
        Pair("r1bqkb1r/pppp1ppp/2n2n2/4p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w KQkq - 4 4",
             "Find the best move for White"),
        Pair("r1bqkbnr/pppp1ppp/2n5/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R w KQkq - 2 3",
             "Develop a piece with tempo"),
        Pair("rnbqkb1r/ppp2ppp/3p1n2/4p3/3PP3/2N5/PPP2PPP/R1BQKBNR w KQkq - 0 4",
             "Find the best central break"),
        Pair("r1bq1rk1/ppp1ppbp/2np1np1/8/3PP3/2N2N2/PPP1BPPP/R1BQ1RK1 w - - 4 7",
             "Find the most active plan"),
        Pair("8/5pk1/6p1/8/8/6P1/5PK1/8 w - - 0 1",
             "King and pawn endgame — find the plan")
    )
    private var currentIndex = 0
    private var engineBestMove = ""

    fun loadNext() {
        currentIndex = (currentIndex + 1) % positions.size
        loadPosition(currentIndex)
    }

    fun loadPosition(index: Int) {
        currentIndex = index
        val (fen, desc) = positions[index]
        engineBestMove = ""
        _trainingState.value = TrainingState(fen = fen, taskDescription = desc)
        viewModelScope.launch { fetchBestMove(fen) }
    }

    private suspend fun fetchBestMove(fen: String) {
        engines.senseiBridge.analyze(fen, depth = 18)
        engines.senseiBridge.analysisFlow.take(1).collect { info ->
            engineBestMove = info.pv.firstOrNull() ?: ""
        }
    }

    fun onStudentMove(uci: String) {
        val state = _trainingState.value
        val attempts = state.attempts + 1
        val solved = uci == engineBestMove
        val feedback = when {
            solved           -> "Correct! Best move: $engineBestMove"
            attempts >= 3    -> "The best move was: $engineBestMove"
            else             -> "Try again ($attempts/3)"
        }
        _trainingState.value = state.copy(
            feedback = feedback,
            bestMove = if (solved || attempts >= 3) engineBestMove else "",
            solved   = solved,
            attempts = attempts
        )
    }

    init { loadPosition(0) }
}
