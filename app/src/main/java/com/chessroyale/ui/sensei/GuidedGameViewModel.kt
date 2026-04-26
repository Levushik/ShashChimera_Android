package com.chessroyale.ui.sensei

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chessroyale.engine.DualEngineController
import com.chessroyale.engine.UCIParser
import com.github.bhlangonijr.chesslib.Board
import com.github.bhlangonijr.chesslib.move.Move
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.abs

/**
 * GuidedGameViewModel — партия под руководством сенсея.
 * Портирует guided_move() + generate_hint() из backend/engine/alexander_wrapper.py.
 */
@HiltViewModel
class GuidedGameViewModel @Inject constructor(
    private val engines: DualEngineController
) : ViewModel() {

    data class GuidedState(
        val fen: String       = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1",
        val hintText: String  = "",
        val feedback: String  = "",
        val scoreText: String = ""
    )

    private val _guidedState = MutableStateFlow(GuidedState())
    val guidedState: StateFlow<GuidedState> = _guidedState.asStateFlow()

    private val board = Board()

    /** Вызывается из ChessBoardView после выбора хода студентом. */
    fun onStudentMove(uci: String) {
        viewModelScope.launch {
            val beforeFen = board.fen
            // применяем ход
            try { board.doMove(Move(uci, board.sideToMove)) } catch (e: Exception) { return@launch }
            val afterFen = board.fen

            // анализируем позицию до хода
            var bestEval  = 0.0
            var afterEval = 0.0
            var bestMove  = ""

            engines.senseiBridge.analyze(beforeFen, depth = 15)
            engines.senseiBridge.analysisFlow.take(1).collect { info ->
                bestEval = scoreToDouble(info.score)
                bestMove = info.pv.firstOrNull() ?: uci
            }

            engines.senseiBridge.analyze(afterFen, depth = 10)
            engines.senseiBridge.analysisFlow.take(1).collect { info ->
                afterEval = scoreToDouble(info.score)
            }

            val evalLoss = abs(bestEval - (-afterEval))
            val feedback = when {
                uci == bestMove  -> "excellent"
                evalLoss < 0.1   -> "good"
                evalLoss < 0.3   -> "acceptable"
                evalLoss < 0.7   -> "inaccuracy"
                else             -> "mistake"
            }

            _guidedState.value = GuidedState(
                fen       = afterFen,
                hintText  = "",
                feedback  = feedback,
                scoreText = "%.2f".format(afterEval)
            )
        }
    }

    /** Запрашивает подсказку — лучший ход Alexander для текущей позиции. */
    fun requestHint() {
        viewModelScope.launch {
            var hint = ""
            engines.senseiBridge.analyze(board.fen, depth = 12)
            engines.senseiBridge.analysisFlow.take(1).collect { info ->
                hint = info.pv.firstOrNull() ?: ""
            }
            _guidedState.update { it.copy(hintText = if (hint.isNotEmpty()) "Hint: $hint" else "") }
        }
    }

    private fun scoreToDouble(score: UCIParser.Score) = when (score) {
        is UCIParser.Score.Cp   -> score.centipawns / 100.0
        is UCIParser.Score.Mate -> if (score.movesTo > 0) 100.0 else -100.0
    }
}
