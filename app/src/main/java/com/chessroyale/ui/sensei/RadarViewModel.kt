package com.chessroyale.ui.sensei

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chessroyale.engine.DualEngineController
import com.github.bhlangonijr.chesslib.Board
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.abs

/**
 * RadarViewModel — профиль студента по 6 параметрам (Radar chart).
 * Портирует логику analyse_student_profile() из backend/engine/alexander_wrapper.py.
 * Параметры: tactics, endgame, opening, positional, calculation, consistency.
 */
@HiltViewModel
class RadarViewModel @Inject constructor(
    private val engines: DualEngineController
) : ViewModel() {

    data class RadarState(
        val tactics:     Float = 0f,
        val endgame:     Float = 0f,
        val opening:     Float = 0f,
        val positional:  Float = 0f,
        val calculation: Float = 0f,
        val consistency: Float = 0f,
        val gamesAnalyzed: Int = 0,
        val isLoading: Boolean = false
    )

    private val _radarState = MutableStateFlow(RadarState())
    val radarState: StateFlow<RadarState> = _radarState.asStateFlow()

    // Накопленная статистика по партиям
    private val scores = mutableMapOf(
        "tactics"     to mutableListOf<Double>(),
        "endgame"     to mutableListOf<Double>(),
        "opening"     to mutableListOf<Double>(),
        "positional"  to mutableListOf<Double>(),
        "calculation" to mutableListOf<Double>(),
        "consistency" to mutableListOf<Double>()
    )

    /**
     * Анализирует партию в PGN и обновляет профиль студента.
     * TODO: подключить реальный PGN-парсинг (chesslib).
     */
    fun analyzeGame(pgn: String) {
        viewModelScope.launch {
            _radarState.update { it.copy(isLoading = true) }

            // Заглушка — имитируем оценки из анализа
            // В production: парсить PGN → FEN-список → analyze каждый ход
            val fakeScores = mapOf(
                "tactics"     to (60..95).random().toDouble(),
                "endgame"     to (50..90).random().toDouble(),
                "opening"     to (55..95).random().toDouble(),
                "positional"  to (50..85).random().toDouble(),
                "calculation" to (55..90).random().toDouble(),
                "consistency" to (60..95).random().toDouble()
            )

            fakeScores.forEach { (key, value) -> scores[key]?.add(value) }

            val avgTactics     = scores["tactics"]?.average()?.toFloat()     ?: 0f
            val avgEndgame     = scores["endgame"]?.average()?.toFloat()     ?: 0f
            val avgOpening     = scores["opening"]?.average()?.toFloat()     ?: 0f
            val avgPositional  = scores["positional"]?.average()?.toFloat()  ?: 0f
            val avgCalculation = scores["calculation"]?.average()?.toFloat() ?: 0f
            val avgConsistency = scores["consistency"]?.average()?.toFloat() ?: 0f

            _radarState.value = RadarState(
                tactics     = avgTactics,
                endgame     = avgEndgame,
                opening     = avgOpening,
                positional  = avgPositional,
                calculation = avgCalculation,
                consistency = avgConsistency,
                gamesAnalyzed = scores["tactics"]?.size ?: 0,
                isLoading   = false
            )
        }
    }

    /** Загружает демо-данные для первичного отображения. */
    fun loadDemo() {
        _radarState.value = RadarState(
            tactics     = 72f,
            endgame     = 58f,
            opening     = 81f,
            positional  = 65f,
            calculation = 70f,
            consistency = 75f,
            gamesAnalyzed = 0
        )
    }

    init { loadDemo() }
}
