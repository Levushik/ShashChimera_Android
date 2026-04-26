# PuzzleSolverFragment.kt + PuzzleSolverViewModel.kt

Решение тактических задач. Загружает задачи с FastAPI (TODO) или из демо-набора.

## PuzzleState

| Поле | Описание |
|------|----------|
| `fen` | Позиция задачи |
| `puzzleIndex` | Номер задачи |
| `rating` | Рейтинг сложности |
| `solution` | Правильный ход (UCI) |
| `feedback` | Correct / Wrong / Skipped |
| `solved` / `skipped` | Статус задачи |

## Fragment Binding

- `chessBoardView` → `viewModel.onMove(uci)`
- `btnNext` — следующая задача; enabled при `solved || skipped`
- `btnSkip` — пропустить, показать ответ
- `tvPuzzleNum`, `tvRating`, `tvFeedback`

## ViewModel

### `onMove(uci)`
Сравнивает с `solution`. Нет ограничения попыток.

### `loadNext()`
`currentIndex + 1` по кольцу демо-задач (5 штук).

### `skip()`
`feedback = "Skipped. Answer: <move>"`, `skipped = true`.
