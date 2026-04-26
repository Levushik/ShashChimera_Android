package com.chessroyale.engine

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.mapNotNull

/**
 * UCIBridge — высокоуровневый фасад над EngineManager.
 * Скрывает UCI-детали: предоставляет методы уровня "задачи" (analyze, getMove, hint).
 * Портирует логику из backend/engine/alexander_wrapper.py и shashchess_wrapper.
 */
class UCIBridge(private val manager: EngineManager) : IEngineBridge {

    // ── Подписки на данные ───────────────────────────────────────────────────

    /** Поток info-строк (глубина, оценка, PV) — для UI анализа. */
    override val analysisFlow: Flow<UCIParser.InfoLine> = manager.infoFlow

    /** Поток лучших ходов. */
    override val bestMoveFlow: Flow<UCIParser.BestMove> = manager.bestMoveFlow

    /** Только последняя строка по наибольшей глубине — для сводки. */
    override val topLineFlow: Flow<UCIParser.InfoLine> = manager.infoFlow
        .filter { it.multipv == 1 }

    // ── Команды анализа ──────────────────────────────────────────────────────

    /**
     * analyze — запустить анализ позиции.
     * Результаты приходят в [analysisFlow], лучший ход — в [bestMoveFlow].
     */
    override suspend fun analyze(fen: String, depth: Int) {
        manager.sendGo(fen = fen, depth = depth)
    }

    /**
     * analyzeMultiPV — анализ с несколькими линиями.
     * Перед вызовом: установить setoption MultiPV.
     */
    override suspend fun analyzeMultiPV(fen: String, depth: Int, lines: Int) {
        manager.applyOption("MultiPV", lines.toString())
        manager.sendGo(fen = fen, depth = depth)
    }

    /**
     * getMove — запросить лучший ход за ограниченное время.
     * Используется в игровом режиме (противник делает ход).
     */
    override suspend fun getMove(fen: String, movetime: Long) {
        manager.sendGo(fen = fen, movetime = movetime)
    }

    /**
     * getSenseiMove — ход Alexander с учётом уровня сложности.
     * Портирует guided_move() из alexander_wrapper.py.
     * difficulty: "beginner" | "easy" | "medium" | "hard" | "expert"
     */
    override suspend fun getSenseiMove(fen: String, difficulty: String) {
        val params = DIFFICULTY_MAP[difficulty] ?: DIFFICULTY_MAP["medium"]!!
        manager.applyOption("Skill Level", params.skillLevel.toString())
        manager.sendGo(fen = fen, depth = params.depth, skillLevel = params.skillLevel)
    }

    /** Остановить текущий расчёт. */
    override fun stopAnalysis() = manager.stop()

    // ── Управление аватаром Alexander ────────────────────────────────────────

    /** Сменить аватар (уровень сложности сенсея). */
    override fun setAvatar(avatarFileName: String) {
        manager.applyOption("Avatar File", avatarFileName)
    }

    // ── Вспомогательные данные ───────────────────────────────────────────────

    data class DifficultyParams(val depth: Int, val skillLevel: Int)

    companion object {
        val DIFFICULTY_MAP = mapOf(
            "beginner" to DifficultyParams(depth = 5,  skillLevel = 3),
            "easy"     to DifficultyParams(depth = 8,  skillLevel = 6),
            "medium"   to DifficultyParams(depth = 12, skillLevel = 10),
            "hard"     to DifficultyParams(depth = 16, skillLevel = 14),
            "expert"   to DifficultyParams(depth = 20, skillLevel = 18)
        )
    }
}
