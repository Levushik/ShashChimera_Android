package com.chessroyale.ui.analysis

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.bhlangonijr.chesslib.Board
import com.github.bhlangonijr.chesslib.Piece
import com.github.bhlangonijr.chesslib.Square
import com.github.bhlangonijr.chesslib.move.Move
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ImportViewModel @Inject constructor() : ViewModel() {

    data class ImportState(
        val fen: String           = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1",
        val statusText: String    = "Paste PGN and press Import",
        val isProcessing: Boolean = false,
        val moveCount: Int        = 0
    )

    private val _importState = MutableStateFlow(ImportState())
    val importState: StateFlow<ImportState> = _importState.asStateFlow()

    fun importPgn(pgn: String) {
        viewModelScope.launch {
            _importState.update { it.copy(isProcessing = true, statusText = "Parsing…") }
            try {
                val movesText = pgn.lines()
                    .filter { !it.startsWith("[") && it.isNotBlank() }
                    .joinToString(" ")
                    .replace(Regex("\\{[^}]*\\}"), "")
                    .replace(Regex("\\d+\\.{1,3}"), "")
                    .replace(Regex("\\$\\d+"), "")
                    .trim()

                val tokens = movesText.split(Regex("\\s+"))
                    .filter { it.isNotBlank() && it !in listOf("1-0", "0-1", "1/2-1/2", "*") }

                val board = Board()
                var count = 0
                for (token in tokens) {
                    val legal = board.legalMoves()
                    // Try UCI first (e.g. "e2e4"), then SAN (e.g. "e4", "Nf3")
                    val move = legal.firstOrNull { it.toString().equals(token, ignoreCase = true) }
                        ?: board.moveFromSan(token)
                    if (move != null) {
                        board.doMove(move)
                        count++
                    }
                }

                _importState.value = ImportState(
                    fen          = board.fen,
                    statusText   = if (count > 0) "Imported $count moves" else "No moves parsed",
                    isProcessing = false,
                    moveCount    = count
                )
            } catch (e: Exception) {
                _importState.update { it.copy(isProcessing = false, statusText = "Error: ${e.message}") }
            }
        }
    }

    fun reset() {
        _importState.value = ImportState()
    }
}

// Matches a SAN token (e.g. "e4", "Nf3", "O-O", "exd5", "e8=Q") against the board's legal moves.
internal fun Board.moveFromSan(san: String): Move? {
    val s = san.trimEnd('+', '#', '!', '?')

    // Castling — king always lands on exactly G1/G8 (kingside) or C1/C8 (queenside)
    if (s == "O-O" || s == "0-0") {
        return legalMoves().firstOrNull { m ->
            val p = getPiece(m.from)
            (p == Piece.WHITE_KING || p == Piece.BLACK_KING) &&
            (m.to.name == "G1" || m.to.name == "G8")
        }
    }
    if (s == "O-O-O" || s == "0-0-0") {
        return legalMoves().firstOrNull { m ->
            val p = getPiece(m.from)
            (p == Piece.WHITE_KING || p == Piece.BLACK_KING) &&
            (m.to.name == "C1" || m.to.name == "C8")
        }
    }

    // Promotion: "e8=Q", "exd8=R"
    val promotion: Char? = if ('=' in s) s.substringAfter('=').first().uppercaseChar() else null
    val base = s.substringBefore('=').replace("x", "")

    val pieceType: Char
    val coords: String
    if (base.first().isUpperCase()) {
        pieceType = base.first()
        coords = base.drop(1)
    } else {
        pieceType = 'P'
        coords = base
    }

    if (coords.length < 2) return null
    val dest = coords.takeLast(2).uppercase()
    val disambiguation = coords.dropLast(2)

    val destSquare = runCatching { Square.valueOf(dest) }.getOrNull() ?: return null

    return legalMoves().firstOrNull { m ->
        if (m.to != destSquare) return@firstOrNull false

        val pt = when (getPiece(m.from)) {
            Piece.WHITE_PAWN,   Piece.BLACK_PAWN   -> 'P'
            Piece.WHITE_KNIGHT, Piece.BLACK_KNIGHT -> 'N'
            Piece.WHITE_BISHOP, Piece.BLACK_BISHOP -> 'B'
            Piece.WHITE_ROOK,   Piece.BLACK_ROOK   -> 'R'
            Piece.WHITE_QUEEN,  Piece.BLACK_QUEEN  -> 'Q'
            Piece.WHITE_KING,   Piece.BLACK_KING   -> 'K'
            else -> return@firstOrNull false
        }
        if (pt != pieceType) return@firstOrNull false

        if (disambiguation.isNotEmpty()) {
            val d = disambiguation.lowercase()
            val fromName = m.from.name.lowercase()
            when {
                d.length == 2    -> if (fromName != d) return@firstOrNull false
                d[0].isLetter()  -> if (fromName[0] != d[0]) return@firstOrNull false
                d[0].isDigit()   -> if (fromName[1] != d[0]) return@firstOrNull false
            }
        }

        if (promotion != null) {
            val promChar = when (m.promotion) {
                Piece.WHITE_QUEEN,  Piece.BLACK_QUEEN  -> 'Q'
                Piece.WHITE_ROOK,   Piece.BLACK_ROOK   -> 'R'
                Piece.WHITE_BISHOP, Piece.BLACK_BISHOP -> 'B'
                Piece.WHITE_KNIGHT, Piece.BLACK_KNIGHT -> 'N'
                else -> return@firstOrNull false
            }
            promChar == promotion
        } else {
            true
        }
    }
}
