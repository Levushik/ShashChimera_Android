package com.chessroyale.ui.sensei

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chessroyale.engine.DualEngineController
import com.github.bhlangonijr.chesslib.Board
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * OpeningTrainerViewModel — тренировка 6 дебютов.
 * Студент воспроизводит дебютную последовательность ход за ходом.
 * Alexander проверяет соответствие теории.
 */
@HiltViewModel
class OpeningTrainerViewModel @Inject constructor(
    private val engines: DualEngineController
) : ViewModel() {

    data class Opening(
        val name: String,
        val moves: List<String>   // UCI
    )

    data class OpeningState(
        val fen: String            = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1",
        val openingName: String    = "",
        val progress: Int          = 0,   // ходов сделано
        val total: Int             = 0,   // всего ходов в теории
        val feedback: String       = "",
        val completed: Boolean     = false
    )

    private val openings = listOf(
        Opening("Ruy Lopez", listOf("e2e4", "e7e5", "g1f3", "b8c6", "f1b5")),
        Opening("Sicilian Defence", listOf("e2e4", "c7c5", "g1f3", "d7d6", "d2d4", "c5d4", "f3d4")),
        Opening("Queen's Gambit", listOf("d2d4", "d7d5", "c2c4")),
        Opening("King's Indian Defence", listOf("d2d4", "g8f6", "c2c4", "g7g6", "b1c3", "f8g7", "e2e4", "d7d6")),
        Opening("French Defence", listOf("e2e4", "e7e6", "d2d4", "d7d5")),
        Opening("Caro-Kann Defence", listOf("e2e4", "c7c6", "d2d4", "d7d5", "b1c3"))
    )

    private val _openingState = MutableStateFlow(OpeningState())
    val openingState: StateFlow<OpeningState> = _openingState.asStateFlow()

    private var currentOpening: Opening? = null
    private var board = Board()

    fun selectOpening(index: Int) {
        val opening = openings.getOrNull(index) ?: return
        currentOpening = opening
        board = Board()
        _openingState.value = OpeningState(
            fen         = board.fen,
            openingName = opening.name,
            total       = opening.moves.size
        )
    }

    fun onStudentMove(uci: String) {
        val opening = currentOpening ?: return
        val state   = _openingState.value
        val expected = opening.moves.getOrNull(state.progress) ?: return

        if (uci == expected) {
            try { board.doMove(uci) } catch (e: Exception) { return }
            val progress  = state.progress + 1
            val completed = progress >= opening.moves.size
            _openingState.value = state.copy(
                fen       = board.fen,
                progress  = progress,
                feedback  = if (completed) "Opening complete!" else "Correct!",
                completed = completed
            )
        } else {
            _openingState.value = state.copy(
                feedback = "Wrong. Expected: $expected"
            )
        }
    }

    fun reset() { currentOpening?.let { selectOpening(openings.indexOf(it)) } }

    fun getOpeningNames(): List<String> = openings.map { it.name }
}
