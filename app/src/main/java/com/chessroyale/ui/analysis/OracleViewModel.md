# OracleViewModel.kt

ViewModel for AI Oracle — parallel analysis with two engines with a verdict on divergence.
Ports `cross_eval()` from `backend/engine/alexander_wrapper.py`.

## OracleState

| Field | Description |
|------|----------|
| `fen` | Analyzed position |
| `alexanderScore` | Formatted Alexander evaluation |
| `shashChessScore` | Formatted ShashChess evaluation |
| `verdict` | Interpretation of divergence (4 levels) |
| `bestMove` | Best move by Alexander |
| `isAnalyzing` | Analysis flag |

## `consult(fen)`

Two `async` in parallel:
1. `senseiBridge.analyze(fen, depth=18)` → `alexScore` + `alexBest`
2. `analysisBridge.analyze(fen, depth=22)` → `shashScore`

### `buildVerdict(diff)`
| Diff | Verdict |
|------|---------|
| `< 0.1` | "Engines agree" |
| `< 0.5` | "Minor disagreement — positional nuance" |
| `< 1.5` | "Significant gap — possible tactical sequence" |
| `>= 1.5` | "Major split — deep calculation required" |
