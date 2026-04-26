package com.chessroyale.ui.analysis

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chessroyale.engine.DualEngineController
import com.chessroyale.engine.UCIParser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CrossEvalViewModel @Inject constructor(
    private val engines: DualEngineController
) : ViewModel() {

    data class CrossEvalState(
        val alexanderScore: String = "–",
        val shashchessScore: String = "–",
        val diff: String = "–"
    )

    private val _crossEvalState = MutableStateFlow(CrossEvalState())
    val crossEvalState: StateFlow<CrossEvalState> = _crossEvalState.asStateFlow()

    private var alexScore: Double? = null
    private var shashScore: Double? = null

    fun evaluate(fen: String) {
        alexScore = null; shashScore = null
        viewModelScope.launch {
            // Alexander — analyze first, then collect the result
            launch {
                engines.senseiBridge.analyze(fen, depth = 18)
                engines.senseiBridge.analysisFlow.take(1).collect { info ->
                    alexScore = scoreToDouble(info.score)
                    updateState()
                }
            }
            // ShashChess — analyze first, then collect the result
            launch {
                engines.analysisBridge.analyze(fen, depth = 18)
                engines.analysisBridge.analysisFlow.take(1).collect { info ->
                    shashScore = scoreToDouble(info.score)
                    updateState()
                }
            }
        }
    }

    private fun updateState() {
        val a = alexScore; val s = shashScore
        _crossEvalState.value = CrossEvalState(
            alexanderScore  = a?.let { "%.2f".format(it) } ?: "…",
            shashchessScore = s?.let { "%.2f".format(it) } ?: "…",
            diff = if (a != null && s != null) "%.2f".format(a - s) else "…"
        )
    }

    private fun scoreToDouble(score: UCIParser.Score): Double = when (score) {
        is UCIParser.Score.Cp   -> score.centipawns / 100.0
        is UCIParser.Score.Mate -> if (score.movesTo > 0) 100.0 else -100.0
    }
}
