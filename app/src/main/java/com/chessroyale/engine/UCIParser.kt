package com.chessroyale.engine

/**
 * UCIParser — парсинг строк UCI-протокола от движка.
 * Все методы чистые (pure functions), без состояния.
 */
object UCIParser {

    // ── Типы данных ──────────────────────────────────────────────────────────

    sealed class Score {
        data class Cp(val centipawns: Int) : Score()       // обычная оценка
        data class Mate(val movesTo: Int) : Score()        // мат в N ходов (отриц. = нам матуют)
    }

    data class InfoLine(
        val depth: Int,
        val seldepth: Int? = null,
        val score: Score,
        val nodes: Long = 0,
        val nps: Long? = null,
        val time: Long? = null,
        val pv: List<String> = emptyList(),
        val multipv: Int = 1,
        val wdl: Triple<Int, Int, Int>? = null   // win/draw/loss per mille
    )

    data class BestMove(
        val move: String,
        val ponder: String? = null
    )

    data class UCIOption(
        val name: String,
        val type: String,                        // spin, check, string, combo, button
        val default: String = "",
        val min: Int? = null,
        val max: Int? = null,
        val vars: List<String> = emptyList()
    )

    // ── Парсеры ──────────────────────────────────────────────────────────────

    /**
     * parseInfo — разбирает строку "info depth N score cp N pv ..."
     * Возвращает null если строка не является info-строкой с обязательными полями.
     */
    fun parseInfo(line: String): InfoLine? {
        if (!line.startsWith("info")) return null
        val tokens = line.split(" ")
        var depth = 0; var seldepth: Int? = null
        var scoreType = ""; var scoreVal = 0
        var nodes = 0L; var nps: Long? = null; var time: Long? = null
        var multipv = 1
        var wdl: Triple<Int, Int, Int>? = null
        val pv = mutableListOf<String>()

        var i = 1
        while (i < tokens.size) {
            when (tokens[i]) {
                "depth"    -> { depth = tokens.getOrNull(++i)?.toIntOrNull() ?: 0 }
                "seldepth" -> { seldepth = tokens.getOrNull(++i)?.toIntOrNull() }
                "score"    -> {
                    scoreType = tokens.getOrNull(++i) ?: ""
                    scoreVal  = tokens.getOrNull(++i)?.toIntOrNull() ?: 0
                }
                "nodes"    -> { nodes = tokens.getOrNull(++i)?.toLongOrNull() ?: 0 }
                "nps"      -> { nps   = tokens.getOrNull(++i)?.toLongOrNull() }
                "time"     -> { time  = tokens.getOrNull(++i)?.toLongOrNull() }
                "multipv"  -> { multipv = tokens.getOrNull(++i)?.toIntOrNull() ?: 1 }
                "wdl"      -> {
                    val w = tokens.getOrNull(++i)?.toIntOrNull() ?: 0
                    val d = tokens.getOrNull(++i)?.toIntOrNull() ?: 0
                    val l = tokens.getOrNull(++i)?.toIntOrNull() ?: 0
                    wdl = Triple(w, d, l)
                }
                "pv"       -> {
                    pv.addAll(tokens.drop(i + 1))
                    break
                }
            }
            i++
        }

        if (depth == 0 || scoreType.isEmpty()) return null

        val score = when (scoreType) {
            "mate" -> Score.Mate(scoreVal)
            else   -> Score.Cp(scoreVal)
        }

        return InfoLine(depth, seldepth, score, nodes, nps, time, pv, multipv, wdl)
    }

    /**
     * parseBestMove — разбирает "bestmove e2e4 ponder e7e5"
     * Возвращает null если строка не начинается с "bestmove".
     */
    fun parseBestMove(line: String): BestMove? {
        if (!line.startsWith("bestmove")) return null
        val parts = line.split(" ")
        val move = parts.getOrNull(1)?.takeIf { it != "(none)" } ?: return null
        val ponder = if (parts.getOrNull(2) == "ponder") parts.getOrNull(3) else null
        return BestMove(move, ponder)
    }

    /**
     * parseOption — разбирает "option name Hash type spin default 16 min 1 max 512"
     * Используется при UCI handshake для построения списка настроек движка.
     */
    fun parseOption(line: String): UCIOption? {
        if (!line.startsWith("option")) return null
        val tokens = line.split(" ")
        var name = ""; var type = ""; var default = ""
        var min: Int? = null; var max: Int? = null
        val vars = mutableListOf<String>()

        var i = 1
        while (i < tokens.size) {
            when (tokens[i]) {
                "name"    -> { name    = tokens.getOrNull(++i) ?: "" }
                "type"    -> { type    = tokens.getOrNull(++i) ?: "" }
                "default" -> { default = tokens.getOrNull(++i) ?: "" }
                "min"     -> { min     = tokens.getOrNull(++i)?.toIntOrNull() }
                "max"     -> { max     = tokens.getOrNull(++i)?.toIntOrNull() }
                "var"     -> { vars.add(tokens.getOrNull(++i) ?: "") }
            }
            i++
        }

        if (name.isEmpty() || type.isEmpty()) return null
        return UCIOption(name, type, default, min, max, vars)
    }

    /** Проверяет что строка — завершение handshake. */
    fun isUciOk(line: String)   = line.trim() == "uciok"
    fun isReadyOk(line: String) = line.trim() == "readyok"
    fun isBestMove(line: String) = line.startsWith("bestmove")
    fun isInfo(line: String)     = line.startsWith("info") && line.contains("depth") && line.contains("score")
}
