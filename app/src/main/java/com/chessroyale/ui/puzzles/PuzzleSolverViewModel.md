# PuzzleSolverViewModel.kt

ViewModel для решения тактических задач. Набор демо-задач (TODO: загрузка с FastAPI).

## PuzzleState

| Поле | Описание |
|------|----------|
| `fen` | Позиция задачи |
| `puzzleIndex` | Номер задачи (0-based) |
| `rating` | Рейтинг сложности |
| `solution` | Правильный ход (UCI) |
| `feedback` | "Correct!" / "Wrong. Try again." / "Skipped. Answer: <move>" |
| `solved` / `skipped` | Статус |

## Методы

### `onMove(uci)`
`uci == solution` → `solved=true`. Нет ограничения попыток.

### `loadNext()`
`currentIndex + 1` по кольцу 5 демо-задач.

### `skip()`
`feedback = "Skipped. Answer: <solution>"`, `skipped = true`.

## Демо-задачи

5 позиций с рейтингами 800–1500.
