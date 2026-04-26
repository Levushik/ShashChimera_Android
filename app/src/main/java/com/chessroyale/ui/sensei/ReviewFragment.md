# ReviewFragment.kt + ReviewViewModel.kt

Разбор партии ход за ходом. Классифицирует каждый ход через Alexander. Портирует `evaluate_student_move()` из `backend/engine/alexander_wrapper.py`.

## ReviewViewModel

### `loadPgn(pgn)`
Парсит PGN → список FEN и UCI-ходов → запускает `analyzeAllMoves()`.

### `evaluateMove(fen, studentMove, afterFen)`
Повторяет логику Python-бэкенда:
1. `analyze(fen, depth=18)` → `bestEval` + `bestMove`
2. `analyze(afterFen, depth=12)` → `afterEval`
3. `evalLoss = abs(bestEval - (-afterEval))`
4. Классификация: `excellent` / `good` (<0.1) / `acceptable` (<0.3) / `inaccuracy` (<0.7) / `mistake`

### `ReviewState`
`fen`, `moveIndex`, `totalMoves`, `feedback`, `evalLoss`, `bestMove`.

## ReviewFragment

`btnPrevMove` / `btnNextMove` → `viewModel.prevMove()` / `nextMove()`.
`tvFeedback` — цветной текст по `colors.xml` (eval_excellent, eval_mistake и т.д.).
`tvEvalLoss` — потеря в пешках со знаком "–".
