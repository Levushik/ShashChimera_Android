# OracleFragment.kt + OracleViewModel.kt

AI Oracle — parallel analysis of position with two engines with verdict on evaluation divergence.
Ports `cross_eval()` from `backend/engine/alexander_wrapper.py`.

## OracleState

| Field | Description |
|------|----------|
| `fen` | Analyzed position |
| `alexanderScore` | Alexander evaluation (format: `"+1.20"`) |
| `shashChessScore` | ShashChess evaluation |
| `verdict` | Interpretation of divergence |
| `bestMove` | Best move by Alexander |
| `isAnalyzing` | Analysis flag (ProgressBar) |

## Fragment Binding

- `etFen` — FEN input
- `btnAsk` → `viewModel.consult(fen)`
- `chessBoardView` — position display
- `tvAlexScore`, `tvShashScore`, `tvVerdict`, `tvBestMove`
- `progressOracle` — `VISIBLE` when `isAnalyzing`

## ViewModel: `consult(fen)`

Two `async` blocks in parallel:
1. `senseiBridge.analyze(fen, depth=18)` → `alexScore + alexBest`
2. `analysisBridge.analyze(fen, depth=22)` → `shashScore`

`buildVerdict(diff)`:
- `diff < 0.1` → "Engines agree"
- `diff < 0.5` → "Minor disagreement — positional nuance"
- `diff < 1.5` → "Significant gap — possible tactical sequence"
- `diff >= 1.5` → "Major split — deep calculation required"
