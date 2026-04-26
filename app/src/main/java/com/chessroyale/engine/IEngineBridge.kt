package com.chessroyale.engine

import kotlinx.coroutines.flow.Flow

interface IEngineBridge {
    val analysisFlow: Flow<UCIParser.InfoLine>
    val bestMoveFlow: Flow<UCIParser.BestMove>
    val topLineFlow: Flow<UCIParser.InfoLine>
    suspend fun analyze(fen: String, depth: Int = 20)
    suspend fun analyzeMultiPV(fen: String, depth: Int = 18, lines: Int = 3)
    suspend fun getMove(fen: String, movetime: Long = 2_000)
    suspend fun getSenseiMove(fen: String, difficulty: String = "medium")
    fun stopAnalysis()
    fun setAvatar(avatarFileName: String) {}
}
