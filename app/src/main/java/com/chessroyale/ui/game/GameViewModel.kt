package com.chessroyale.ui.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chessroyale.engine.DualEngineController
import com.chessroyale.engine.UCIParser
import com.github.bhlangonijr.chesslib.Board
import com.github.bhlangonijr.chesslib.Side
import com.github.bhlangonijr.chesslib.Square
import com.github.bhlangonijr.chesslib.move.Move
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import javax.inject.Inject

/**
 * GameViewModel — логика игровой партии.
 * Управляет ходами, таймером, запросами к движку.
 */
@HiltViewModel
class GameViewModel @Inject constructor(
    private val engines: DualEngineController
) : ViewModel() {

    // ── Состояние игры ───────────────────────────────────────────────────────

    data class GameState(
        val fen: String = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1",
        val playerSide: Side = Side.WHITE,
        val difficulty: String = "medium",
        val isPlayerTurn: Boolean = true,
        val gameOver: Boolean = false,
        val result: GameResult? = null,
        val lastMoveFrom: Square? = null,
        val lastMoveTo: Square? = null,
        val engineThinking: Boolean = false
    )

    enum class GameResult { WHITE_WINS, BLACK_WINS, DRAW }

    private val _gameState = MutableStateFlow(GameState())
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    /** Лучший ход движка для отображения стрелки (опционально). */
    val engineBestMove: SharedFlow<UCIParser.BestMove> = engines.analysisBridge.bestMoveFlow
        .shareIn(viewModelScope, SharingStarted.WhileSubscribed())

    private val board = Board()

    // ── Инициализация ────────────────────────────────────────────────────────

    fun startGame(playerSide: Side, difficulty: String) {
        board.loadFromFen("rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1")
        _gameState.value = GameState(
            fen = board.fen,
            playerSide = playerSide,
            difficulty = difficulty,
            isPlayerTurn = playerSide == Side.WHITE
        )
        // Если играем за чёрных — движок ходит первым
        if (playerSide == Side.BLACK) requestEngineMove()
    }

    // ── Ходы ─────────────────────────────────────────────────────────────────

    fun onPlayerMove(from: Square, to: Square) {
        val state = _gameState.value
        if (!state.isPlayerTurn || state.gameOver) return

        val move = Move(from, to)
        if (!board.legalMoves().contains(move)) return

        board.doMove(move)
        val newFen = board.fen

        _gameState.value = state.copy(
            fen = newFen,
            isPlayerTurn = false,
            lastMoveFrom = from,
            lastMoveTo = to,
            engineThinking = true
        )

        checkGameOver()
        if (!_gameState.value.gameOver) requestEngineMove()
    }

    private fun requestEngineMove() {
        viewModelScope.launch {
            // Subscribe before sending go so we don't miss the bestmove response
            val moveJob = async { engines.analysisBridge.bestMoveFlow.first() }

            engines.analysisBridge.getSenseiMove(
                fen = board.fen,
                difficulty = _gameState.value.difficulty
            )

            val bestMove = withTimeoutOrNull(30_000) { moveJob.await() }
            if (bestMove != null) {
                applyEngineMove(bestMove.move)
            } else {
                _gameState.update { it.copy(engineThinking = false) }
            }
        }
    }

    private fun applyEngineMove(uciMove: String) {
        try {
            val move = Move(uciMove, board.sideToMove)
            val from = move.from
            val to = move.to
            board.doMove(move)
            _gameState.value = _gameState.value.copy(
                fen = board.fen,
                isPlayerTurn = true,
                lastMoveFrom = from,
                lastMoveTo = to,
                engineThinking = false
            )
            checkGameOver()
        } catch (e: Exception) {
            _gameState.value = _gameState.value.copy(engineThinking = false)
        }
    }

    private fun checkGameOver() {
        if (board.isMated) {
            val winner = if (board.sideToMove == Side.WHITE) GameResult.BLACK_WINS else GameResult.WHITE_WINS
            _gameState.value = _gameState.value.copy(gameOver = true, result = winner)
        } else if (board.isDraw) {
            _gameState.value = _gameState.value.copy(gameOver = true, result = GameResult.DRAW)
        }
    }

    fun flipBoard() {
        _gameState.update { it.copy(playerSide = if (it.playerSide == Side.WHITE) Side.BLACK else Side.WHITE) }
    }

    fun resign() {
        val loser = _gameState.value.playerSide
        val result = if (loser == Side.WHITE) GameResult.BLACK_WINS else GameResult.WHITE_WINS
        _gameState.update { it.copy(gameOver = true, result = result) }
    }

    override fun onCleared() {
        engines.analysisBridge.stopAnalysis()
        super.onCleared()
    }
}
