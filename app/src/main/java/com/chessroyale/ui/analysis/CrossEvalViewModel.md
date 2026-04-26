# CrossEvalViewModel.kt

ViewModel for cross-evaluation of position with two engines in parallel.

## CrossEvalState

| Field | Description |
|------|----------|
| `fen` | Analyzed position |
| `alexanderScore` | Alexander evaluation |
| `shashChessScore` | ShashChess evaluation |
| `diff` | Difference in evaluations |
| `isAnalyzing` | Analysis flag |

## Methods

### `evaluate(fen)`
Two parallel `launch`:
- `senseiBridge.analyze(fen, depth=18)` → `alexanderScore`
- `analysisBridge.analyze(fen, depth=22)` → `shashChessScore`

After both: `diff = abs(alex - shash)`, updates `_crossEvalState`.

### `updateState()`
Called when both results are ready (via `CompletableDeferred` or counter).
