# ReviewViewModel.kt

ViewModel для разбора партии ход за ходом через Alexander.
Портирует `evaluate_student_move()` из `backend/engine/alexander_wrapper.py`.

## ReviewState

| Поле | Описание |
|------|----------|
| `fen` | Позиция на текущем ходу |
| `moveIndex` | Индекс текущего хода |
| `totalMoves` | Всего ходов в партии |
| `feedback` | Классификация хода |
| `evalLoss` | Потеря в пешках |
| `bestMove` | Лучший ход в позиции |

## Методы

### `loadPgn(pgn)`
Парсит PGN → список FEN + UCI-ходов → `analyzeAllMoves()`.
TODO: парсинг через `chesslib`.

### `analyzeAllMoves()`
Последовательно для каждого хода:
1. `analyze(beforeFen, depth=18)` → `bestEval` + `bestMove`
2. `analyze(afterFen, depth=12)` → `afterEval`
3. `evalLoss = abs(bestEval - (-afterEval))`
4. Классификация: `excellent` / `good` (<0.1) / `acceptable` (<0.3) / `inaccuracy` (<0.7) / `mistake`

### `nextMove()` / `prevMove()`
`showMove(index ± 1)` с `coerceAtMost/AtLeast`.

### `showMove(index)`
Обновляет `_reviewState` из кешированных списков `feedbacks`, `evalLosses`, `bestMoves`.
