# AnalysisViewModel.kt

ViewModel для анализа позиции через ShashChess (высокоточный движок).

## AnalysisState

| Поле | Описание |
|------|----------|
| `depth` | Достигнутая глубина |
| `scoreText` | Форматированная оценка (`"+1.20"` / `"M3"`) |
| `bestMove` | Лучший ход |
| `pvText` | Главный вариант (PV) |

## Методы

### `analyze(fen, depth=25)`
`analysisBridge.analyze(fen, depth)` → подписывается на `infoFlow` (обновления в реальном времени) и `bestMoveFlow` (финальный ход).

### `onBoardMove(from, to)`
Обновляет внутреннюю `Board`, сохраняет `currentFen`.

### `stop()`
`analysisBridge.stopSearch()` — останавливает текущий анализ.

### `formatScore(score)`
`UCIParser.Score.Cp` → `"+1.20"`, `Score.Mate` → `"M3"` / `"-M2"`.

## Движок

`analysisBridge` (ShashChess, depth=25 по умолчанию).
