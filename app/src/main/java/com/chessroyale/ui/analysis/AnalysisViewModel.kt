package com.chessroyale.ui.analysis

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chessroyale.engine.DualEngineController
import com.chessroyale.engine.UCIParser
import com.github.bhlangonijr.chesslib.Board
import com.github.bhlangonijr.chesslib.Square
import com.github.bhlangonijr.chesslib.move.Move
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AnalysisViewModel @Inject constructor(
    private val engines: DualEngineController
) : ViewModel() {

    data class AnalysisState(
        val depth: Int = 0,
        val scoreText: String = "–",
        val bestMove: String? = null,
        val pvText: String = ""
    )

    private val _analysisState = MutableStateFlow(AnalysisState())
    val analysisState: StateFlow<AnalysisState> = _analysisState.asStateFlow()

    private val board = Board()
    var currentFen: String = board.fen
        private set

    fun analyze(fen: String) {
        currentFen = fen
        board.loadFromFen(fen)
        viewModelScope.launch {
            // Подписка на info-поток
            launch {
                engines.analysisBridge.analysisFlow.collect { info ->
                    _analysisState.value = AnalysisState(
                        depth = info.depth,
                        scoreText = formatScore(info.score),
                        pvText = info.pv.take(8).joinToString(" ")
                    )
                }
            }
            // Лучший ход
            launch {
                engines.analysisBridge.bestMoveFlow.take(1).collect { best ->
                    _analysisState.value = _analysisState.value.copy(bestMove = best.move)
                }
            }
            engines.analysisBridge.analyze(fen, depth = 25)
        }
    }

    fun onBoardMove(from: Square, to: Square) {
        val move = Move(from, to)
        if (board.legalMoves().contains(move)) {
            board.doMove(move)
            currentFen = board.fen
        }
    }

    fun stop() = engines.analysisBridge.stopAnalysis()

    private fun formatScore(score: UCIParser.Score): String = when (score) {
        is UCIParser.Score.Cp   -> "%.2f".format(score.centipawns / 100.0)
        is UCIParser.Score.Mate -> "M${score.movesTo}"
    }

    override fun onCleared() { engines.analysisBridge.stopAnalysis(); super.onCleared() }
}
