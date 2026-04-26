package com.chessroyale.ui.analysis

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chessroyale.engine.DualEngineController
import com.chessroyale.engine.UCIParser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.abs

/**
 * OracleViewModel — параллельный анализ двумя движками.
 * Портирует cross_eval() из backend/engine/alexander_wrapper.py.
 * Verdict: расхождение оценок интерпретируется как тактический / позиционный спор.
 */
@HiltViewModel
class OracleViewModel @Inject constructor(
    private val engines: DualEngineController
) : ViewModel() {

    data class OracleState(
        val fen: String             = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1",
        val alexanderScore: String  = "",
        val shashChessScore: String = "",
        val verdict: String         = "",
        val bestMove: String?       = null,
        val isAnalyzing: Boolean    = false
    )

    private val _oracleState = MutableStateFlow(OracleState())
    val oracleState: StateFlow<OracleState> = _oracleState.asStateFlow()

    fun consult(fen: String) {
        viewModelScope.launch {
            _oracleState.update { it.copy(fen = fen, isAnalyzing = true) }

            // Параллельный запрос к обоим движкам
            var alexScore = 0.0
            var alexBest  = ""
            var shashScore = 0.0

            val alexJob = async {
                engines.senseiBridge.analyze(fen, depth = 18)
                engines.senseiBridge.analysisFlow.take(1).collect { info ->
                    alexScore = scoreToDouble(info.score)
                    alexBest  = info.pv.firstOrNull() ?: ""
                }
            }

            val shashJob = async {
                engines.analysisBridge.analyze(fen, depth = 22)
                engines.analysisBridge.analysisFlow.take(1).collect { info ->
                    shashScore = scoreToDouble(info.score)
                }
            }

            alexJob.await()
            shashJob.await()

            val diff    = abs(alexScore - shashScore)
            val verdict = buildVerdict(alexScore, shashScore, diff)

            _oracleState.value = OracleState(
                fen             = fen,
                alexanderScore  = "Alexander: ${formatScore(alexScore)}",
                shashChessScore = "ShashChess: ${formatScore(shashScore)}",
                verdict         = verdict,
                bestMove        = alexBest.ifEmpty { null },
                isAnalyzing     = false
            )
        }
    }

    fun onMove(uci: String) {
        // Обновляем FEN в state, чтобы доска следовала за ходами
        _oracleState.update { it.copy(fen = it.fen) }
    }

    private fun buildVerdict(alex: Double, shash: Double, diff: Double): String = when {
        diff < 0.1  -> "Engines agree: ${formatScore(alex)}"
        diff < 0.5  -> "Minor disagreement (Δ${formatScore(diff)}). Likely positional nuance."
        diff < 1.5  -> "Significant gap (Δ${formatScore(diff)}). Possible tactical sequence."
        else        -> "Major split (Δ${formatScore(diff)}). Deep calculation required."
    }

    private fun formatScore(v: Double): String = if (v >= 0) "+%.2f".format(v) else "%.2f".format(v)

    private fun scoreToDouble(score: UCIParser.Score) = when (score) {
        is UCIParser.Score.Cp   -> score.centipawns / 100.0
        is UCIParser.Score.Mate -> if (score.movesTo > 0) 100.0 else -100.0
    }
}
