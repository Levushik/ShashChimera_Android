# AnalysisViewModel.kt

ViewModel for position analysis via ShashChess (high-precision engine).

## AnalysisState

| Field | Description |
|------|----------|
| `depth` | Achieved depth |
| `scoreText` | Formatted evaluation (`"+1.20"` / `"M3"`) |
| `bestMove` | Best move |
| `pvText` | Main variation (PV) |

## Methods

### `analyze(fen, depth=25)`
`analysisBridge.analyze(fen, depth)` → subscribes to `infoFlow` (real-time updates) and `bestMoveFlow` (final move).

### `onBoardMove(from, to)`
Updates internal `Board`, saves `currentFen`.

### `stop()`
`analysisBridge.stopSearch()` — stops current analysis.

### `formatScore(score)`
`UCIParser.Score.Cp` → `"+1.20"`, `Score.Mate` → `"M3"` / `"-M2"`.

## Engine

`analysisBridge` (ShashChess, depth=25 by default).
