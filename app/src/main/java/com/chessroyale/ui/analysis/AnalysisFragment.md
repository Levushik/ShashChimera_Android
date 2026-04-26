# AnalysisFragment.kt + AnalysisViewModel.kt

Анализ произвольной позиции через ShashChess.

## AnalysisFragment

`btnAnalyze` → берёт FEN из `etFen` (или стартовую позицию) → `viewModel.analyze(fen)` + `chessBoardView.setPosition(fen)`.
`chessBoardView.onMoveSelected` → `viewModel.onBoardMove()` → обновляет `etFen` текущим FEN.
Подписка на `analysisState` → обновляет `tvDepth`, `tvScore`, `tvBestMove`, `tvPv`.
`btnStop` → `viewModel.stop()`.

## AnalysisViewModel

### `analyze(fen)`
1. Параллельно подписывается на `analysisFlow` (обновляет UI при каждой info-строке) и `bestMoveFlow.take(1)`
2. Вызывает `analysisBridge.analyze(fen, depth=25)` — ShashChess

### `AnalysisState`
| Поле | Описание |
|------|---------|
| `depth` | Текущая глубина |
| `scoreText` | "0.42" или "M5" |
| `bestMove` | UCI ход после bestmove |
| `pvText` | Первые 8 ходов PV через пробел |

### `formatScore(score)`
`Score.Cp` → делит на 100 → "0.42". `Score.Mate` → "M5".
