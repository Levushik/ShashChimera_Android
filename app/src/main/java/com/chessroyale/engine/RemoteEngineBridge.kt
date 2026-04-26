package com.chessroyale.engine

import android.util.Log
import com.chessroyale.api.ChessRoyaleApi
import com.chessroyale.data.models.AnalysisRequestDto
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

class RemoteEngineBridge(private val api: ChessRoyaleApi) : IEngineBridge {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _analysisFlow = MutableSharedFlow<UCIParser.InfoLine>(extraBufferCapacity = 32)
    private val _bestMoveFlow = MutableSharedFlow<UCIParser.BestMove>(extraBufferCapacity = 8)

    override val analysisFlow: Flow<UCIParser.InfoLine> = _analysisFlow
    override val bestMoveFlow: Flow<UCIParser.BestMove> = _bestMoveFlow
    override val topLineFlow: Flow<UCIParser.InfoLine> = _analysisFlow.filter { it.multipv == 1 }

    override suspend fun analyze(fen: String, depth: Int) {
        scope.launch {
            try {
                val resp = api.analyzePosition(AnalysisRequestDto(fen = fen, depth = depth, multipv = 1))
                val score = if (resp.mateIn != null)
                    UCIParser.Score.Mate(resp.mateIn)
                else
                    UCIParser.Score.Cp((resp.evaluation * 100).toInt())
                val pv = resp.lines.firstOrNull()?.moves ?: listOf(resp.bestMove)
                _analysisFlow.emit(UCIParser.InfoLine(depth = depth, score = score, pv = pv, multipv = 1))
                _bestMoveFlow.emit(UCIParser.BestMove(move = resp.bestMove, ponder = null))
            } catch (e: Exception) {
                Log.e("RemoteEngineBridge", "analyze failed: ${e.message}")
            }
        }
    }

    override suspend fun analyzeMultiPV(fen: String, depth: Int, lines: Int) {
        scope.launch {
            try {
                val resp = api.analyzePosition(AnalysisRequestDto(fen = fen, depth = depth, multipv = lines))
                resp.lines.forEachIndexed { i, line ->
                    val score = UCIParser.Score.Cp((line.evaluation * 100).toInt())
                    _analysisFlow.emit(UCIParser.InfoLine(depth = line.depth, score = score, pv = line.moves, multipv = i + 1))
                }
                _bestMoveFlow.emit(UCIParser.BestMove(move = resp.bestMove, ponder = null))
            } catch (e: Exception) {
                Log.e("RemoteEngineBridge", "analyzeMultiPV failed: ${e.message}")
            }
        }
    }

    override suspend fun getMove(fen: String, movetime: Long) = analyze(fen, depth = 18)

    override suspend fun getSenseiMove(fen: String, difficulty: String) {
        val depth = when (difficulty) {
            "beginner" -> 5; "easy" -> 8; "hard" -> 16; "expert" -> 20
            else -> 12
        }
        analyze(fen, depth = depth)
    }

    override fun stopAnalysis() { /* HTTP calls can't be stopped mid-flight, no-op */ }
    override fun setAvatar(avatarFileName: String) { /* remote doesn't support avatars */ }
}
