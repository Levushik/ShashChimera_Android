package com.chessroyale.ui.sensei

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chessroyale.engine.DualEngineController
import com.chessroyale.engine.UCIParser
import com.chessroyale.ui.analysis.moveFromSan
import com.github.bhlangonijr.chesslib.Board
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.abs

/**
 * ReviewViewModel — разбор партии через Alexander.
 * Портирует evaluate_student_move() из backend/engine/alexander_wrapper.py.
 */
@HiltViewModel
class ReviewViewModel @Inject constructor(
    private val engines: DualEngineController
) : ViewModel() {

    data class ReviewState(
        val fen: String = "",
        val moveIndex: Int = 0,
        val totalMoves: Int = 0,
        val feedback: String = "",
        val evalLoss: Double = 0.0,
        val bestMove: String? = null
    )

    private val _reviewState = MutableStateFlow(ReviewState())
    val reviewState: StateFlow<ReviewState> = _reviewState.asStateFlow()

    private val fens = mutableListOf<String>()   // FEN после каждого хода
    private val moves = mutableListOf<String>()  // UCI ходы
    private var feedbacks = mutableListOf<String>()
    private var evalLosses = mutableListOf<Double>()
    private var bestMoves = mutableListOf<String?>()

    fun loadPgn(pgn: String) {
        val board = Board()
        fens.clear(); moves.clear(); feedbacks.clear(); evalLosses.clear(); bestMoves.clear()
        fens.add(board.fen)

        val movesText = pgn.lines()
            .filter { !it.startsWith("[") && it.isNotBlank() }
            .joinToString(" ")
            .replace(Regex("\\{[^}]*\\}"), "")
            .replace(Regex("\\d+\\.{1,3}"), "")
            .replace(Regex("\\$\\d+"), "")
            .trim()

        movesText.split(Regex("\\s+"))
            .filter { it.isNotBlank() && it !in listOf("1-0", "0-1", "1/2-1/2", "*") }
            .forEach { token ->
                val legal = board.legalMoves()
                val move = legal.firstOrNull { it.toString().equals(token, ignoreCase = true) }
                    ?: board.moveFromSan(token)
                if (move != null) {
                    board.doMove(move)
                    moves.add(move.toString())
                    fens.add(board.fen)
                }
            }

        analyzeAllMoves()
    }

    private fun analyzeAllMoves() {
        viewModelScope.launch {
            moves.forEachIndexed { i, move ->
                val beforeFen = fens[i]
                val afterFen  = fens.getOrElse(i + 1) { fens[i] }
                val result = evaluateMove(beforeFen, move, afterFen)
                feedbacks.add(result.first)
                evalLosses.add(result.second)
                bestMoves.add(null) // заполняется из bestMove
            }
            showMove(0)
        }
    }

    /**
     * evaluateMove — портирует evaluate_student_move() из alexander_wrapper.py.
     * Возвращает (feedback, evalLoss).
     */
    private suspend fun evaluateMove(
        fen: String, studentMove: String, afterFen: String
    ): Pair<String, Double> {
        var bestEval = 0.0
        var afterEval = 0.0
        var bestMoveResult = ""

        engines.senseiBridge.analyze(fen, depth = 18)
        engines.senseiBridge.analysisFlow.take(1).collect { info ->
            bestEval = scoreToDouble(info.score)
            bestMoveResult = info.pv.firstOrNull() ?: studentMove
        }

        engines.senseiBridge.analyze(afterFen, depth = 12)
        engines.senseiBridge.analysisFlow.take(1).collect { info ->
            afterEval = scoreToDouble(info.score)
        }

        val isBest = studentMove == bestMoveResult
        val evalLoss = abs(bestEval - (-afterEval))

        val feedback = when {
            isBest       -> "excellent"
            evalLoss < 0.1 -> "good"
            evalLoss < 0.3 -> "acceptable"
            evalLoss < 0.7 -> "inaccuracy"
            else           -> "mistake"
        }
        return Pair(feedback, evalLoss)
    }

    fun nextMove() = showMove((_reviewState.value.moveIndex + 1).coerceAtMost(fens.size - 1))
    fun prevMove() = showMove((_reviewState.value.moveIndex - 1).coerceAtLeast(0))

    private fun showMove(index: Int) {
        _reviewState.value = ReviewState(
            fen        = fens.getOrElse(index) { "" },
            moveIndex  = index,
            totalMoves = moves.size,
            feedback   = feedbacks.getOrElse(index) { "" },
            evalLoss   = evalLosses.getOrElse(index) { 0.0 },
            bestMove   = bestMoves.getOrElse(index) { null }
        )
    }

    private fun scoreToDouble(score: UCIParser.Score) = when (score) {
        is UCIParser.Score.Cp   -> score.centipawns / 100.0
        is UCIParser.Score.Mate -> if (score.movesTo > 0) 100.0 else -100.0
    }
}
