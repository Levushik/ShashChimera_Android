# GuidedGameViewModel.kt

ViewModel для партии под руководством сенсея.
Портирует `guided_move()` + `generate_hint()` из `backend/engine/alexander_wrapper.py`.

## GuidedState

| Поле | Тип | Описание |
|------|-----|----------|
| `fen` | `String` | Текущая позиция |
| `hintText` | `String` | Подсказка от Alexander (лучший ход) |
| `feedback` | `String` | Оценка последнего хода студента |
| `scoreText` | `String` | Eval в пешках |

## Методы

### `onStudentMove(uci)`
1. `board.doMove(uci)` — применяет ход на внутренней доске.
2. `analyze(beforeFen, depth=15)` → `bestEval` + `bestMove`.
3. `analyze(afterFen, depth=10)` → `afterEval`.
4. `evalLoss = abs(bestEval - (-afterEval))`.
5. Классификация: identical to `evaluateMove()` in `ReviewViewModel`.
6. Обновляет `_guidedState`.

### `requestHint()`
`analyze(fen, depth=12)` → `pv[0]` → `hintText = "Hint: <uci>"`.

## Движок

Использует `engines.senseiBridge` (Alexander). ShashChess не используется.

## Доска

`com.github.bhlangonijr.chesslib.Board` — внутреннее состояние партии.
