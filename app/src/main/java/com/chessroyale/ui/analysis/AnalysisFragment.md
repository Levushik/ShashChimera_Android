# AnalysisFragment.kt + AnalysisViewModel.kt

Analysis of arbitrary position via ShashChess.

## AnalysisFragment

`btnAnalyze` → takes FEN from `etFen` (or starting position) → `viewModel.analyze(fen)` + `chessBoardView.setPosition(fen)`.
`chessBoardView.onMoveSelected` → `viewModel.onBoardMove()` → updates `etFen` with current FEN.
Subscription to `analysisState` → updates `tvDepth`, `tvScore`, `tvBestMove`, `tvPv`.
`btnStop` → `viewModel.stop()`.

## AnalysisViewModel

### `analyze(fen)`
1. Subscribes in parallel to `analysisFlow` (updates UI on each info-line) and `bestMoveFlow.take(1)`
2. Calls `analysisBridge.analyze(fen, depth=25)` — ShashChess

### `AnalysisState`
| Field | Description |
|------|---------|
| `depth` | Current depth |
| `scoreText` | "0.42" or "M5" |
| `bestMove` | UCI move after bestmove |
| `pvText` | First 8 moves of PV separated by space |

### `formatScore(score)`
`Score.Cp` → divides by 100 → "0.42". `Score.Mate` → "M5".
