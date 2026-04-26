package com.chessroyale.ui.game

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import com.github.bhlangonijr.chesslib.Board
import com.github.bhlangonijr.chesslib.Piece
import com.github.bhlangonijr.chesslib.Side
import com.github.bhlangonijr.chesslib.Square

/**
 * ChessBoardView — кастомная View шахматной доски на Canvas.
 * Unicode фигуры, подсветка последнего хода и легальных ходов, flip для чёрных.
 */
class ChessBoardView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    // ── Callbacks ────────────────────────────────────────────────────────────
    var onMoveSelected: ((from: Square, to: Square) -> Unit)? = null

    // ── Состояние доски ──────────────────────────────────────────────────────
    private var board = Board()
    private var flipped = false           // true = играем за чёрных
    private var selectedSquare: Square? = null
    private var legalTargets: Set<Square> = emptySet()
    private var lastMoveFrom: Square? = null
    private var lastMoveTo: Square? = null

    // ── Геометрия ────────────────────────────────────────────────────────────
    private var cellSize = 0f
    private var boardOffset = 0f   // отступ для квадратной доски по центру

    // ── Краски ───────────────────────────────────────────────────────────────
    private val lightPaint  = Paint().apply { color = Color.parseColor("#F0D9B5") }
    private val darkPaint   = Paint().apply { color = Color.parseColor("#B58863") }
    private val selectPaint = Paint().apply { color = Color.parseColor("#7FFF0000"); style = Paint.Style.FILL }
    private val lastMovePaint = Paint().apply { color = Color.parseColor("#7FFFFF00"); style = Paint.Style.FILL }
    private val legalDotPaint = Paint().apply { color = Color.parseColor("#7F000000"); style = Paint.Style.FILL; isAntiAlias = true }
    private val piecePaint  = Paint().apply { isAntiAlias = true; textAlign = Paint.Align.CENTER }

    // ── Unicode фигуры ───────────────────────────────────────────────────────
    private val pieceUnicode = mapOf(
        Piece.WHITE_KING   to "♔", Piece.WHITE_QUEEN  to "♕",
        Piece.WHITE_ROOK   to "♖", Piece.WHITE_BISHOP to "♗",
        Piece.WHITE_KNIGHT to "♘", Piece.WHITE_PAWN   to "♙",
        Piece.BLACK_KING   to "♚", Piece.BLACK_QUEEN  to "♛",
        Piece.BLACK_ROOK   to "♜", Piece.BLACK_BISHOP to "♝",
        Piece.BLACK_KNIGHT to "♞", Piece.BLACK_PAWN   to "♟"
    )

    // ── Публичный API ────────────────────────────────────────────────────────

    fun setPosition(fen: String) {
        board = Board()
        board.loadFromFen(fen)
        selectedSquare = null
        legalTargets = emptySet()
        invalidate()
    }

    fun setLastMove(from: Square?, to: Square?) {
        lastMoveFrom = from
        lastMoveTo = to
        invalidate()
    }

    fun flip(playAsBlack: Boolean) {
        flipped = playAsBlack
        invalidate()
    }

    fun getBoard(): Board = board

    // ── Отрисовка ────────────────────────────────────────────────────────────

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        val size = minOf(w, h).toFloat()
        cellSize = size / 8f
        boardOffset = (maxOf(w, h) - size) / 2f
        piecePaint.textSize = cellSize * 0.75f
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        drawSquares(canvas)
        drawHighlights(canvas)
        drawPieces(canvas)
        drawLegalDots(canvas)
    }

    private fun drawSquares(canvas: Canvas) {
        for (rank in 0..7) for (file in 0..7) {
            val paint = if ((rank + file) % 2 == 0) lightPaint else darkPaint
            canvas.drawRect(squareRect(file, rank), paint)
        }
    }

    private fun drawHighlights(canvas: Canvas) {
        lastMoveFrom?.let { sq ->
            val (f, r) = squareToFileRank(sq)
            canvas.drawRect(squareRect(f, r), lastMovePaint)
        }
        lastMoveTo?.let { sq ->
            val (f, r) = squareToFileRank(sq)
            canvas.drawRect(squareRect(f, r), lastMovePaint)
        }
        selectedSquare?.let { sq ->
            val (f, r) = squareToFileRank(sq)
            canvas.drawRect(squareRect(f, r), selectPaint)
        }
    }

    private fun drawPieces(canvas: Canvas) {
        for (square in Square.values()) {
            if (square == Square.NONE) continue
            val piece = board.getPiece(square)
            if (piece == Piece.NONE) continue
            val symbol = pieceUnicode[piece] ?: continue
            val (file, rank) = squareToFileRank(square)
            val x = boardOffset + file * cellSize + cellSize / 2f
            val y = boardOffset + rank * cellSize + cellSize * 0.72f
            // Тень
            piecePaint.color = Color.BLACK
            piecePaint.setShadowLayer(3f, 1f, 1f, Color.BLACK)
            canvas.drawText(symbol, x + 1f, y + 1f, piecePaint)
            // Фигура
            piecePaint.color = if (piece.pieceSide == Side.WHITE) Color.WHITE else Color.parseColor("#1A1D24")
            piecePaint.clearShadowLayer()
            canvas.drawText(symbol, x, y, piecePaint)
        }
    }

    private fun drawLegalDots(canvas: Canvas) {
        for (sq in legalTargets) {
            val (file, rank) = squareToFileRank(sq)
            val cx = boardOffset + file * cellSize + cellSize / 2f
            val cy = boardOffset + rank * cellSize + cellSize / 2f
            val hasPiece = board.getPiece(sq) != Piece.NONE
            if (hasPiece) {
                // Кольцо вокруг клетки с фигурой
                val ring = Paint().apply { color = Color.parseColor("#7F000000"); style = Paint.Style.STROKE; strokeWidth = cellSize * 0.08f; isAntiAlias = true }
                canvas.drawCircle(cx, cy, cellSize * 0.45f, ring)
            } else {
                canvas.drawCircle(cx, cy, cellSize * 0.15f, legalDotPaint)
            }
        }
    }

    // ── Touch ────────────────────────────────────────────────────────────────

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action != MotionEvent.ACTION_UP) return true
        val square = touchToSquare(event.x, event.y) ?: return true
        handleTap(square)
        return true
    }

    private fun handleTap(tapped: Square) {
        val currentSelected = selectedSquare
        if (currentSelected == null) {
            // Выбираем фигуру
            val piece = board.getPiece(tapped)
            if (piece == Piece.NONE) return
            if (piece.pieceSide != board.sideToMove) return
            selectedSquare = tapped
            legalTargets = board.legalMoves()
                .filter { it.from == tapped }
                .map { it.to }
                .toSet()
        } else {
            if (tapped in legalTargets) {
                // Совершаем ход
                onMoveSelected?.invoke(currentSelected, tapped)
                lastMoveFrom = currentSelected
                lastMoveTo = tapped
            }
            selectedSquare = null
            legalTargets = emptySet()
        }
        invalidate()
    }

    // ── Координатные утилиты ─────────────────────────────────────────────────

    private fun squareToFileRank(square: Square): Pair<Int, Int> {
        val ordinal = square.ordinal  // a1=0, b1=1 ... h8=63
        val file = ordinal % 8
        val rank = ordinal / 8
        return if (flipped) Pair(7 - file, rank) else Pair(file, 7 - rank)
    }

    private fun touchToSquare(x: Float, y: Float): Square? {
        val bx = x - boardOffset
        val by = y - boardOffset
        if (bx < 0 || by < 0 || bx >= cellSize * 8 || by >= cellSize * 8) return null
        val displayFile = (bx / cellSize).toInt()
        val displayRank = (by / cellSize).toInt()
        val file = if (flipped) 7 - displayFile else displayFile
        val rank = if (flipped) displayRank else 7 - displayRank
        return Square.values().firstOrNull { it.ordinal == rank * 8 + file }
    }

    private fun squareRect(file: Int, rank: Int) = RectF(
        boardOffset + file * cellSize,
        boardOffset + rank * cellSize,
        boardOffset + (file + 1) * cellSize,
        boardOffset + (rank + 1) * cellSize
    )
}
