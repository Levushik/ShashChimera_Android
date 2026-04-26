# CrossEvalFragment.kt + CrossEvalViewModel.kt

Comparison of Alexander evaluation (sensei) vs ShashChess (analysis) on one position.

## CrossEvalViewModel

### `evaluate(fen)`
Runs both engines in parallel at depth 18. Collects one `InfoLine` from each, calculates `diff = alexander - shashchess`.

### `CrossEvalState`
`alexanderScore`, `shashchessScore` (string "0.42" or "…"), `diff` (delta).

## CrossEvalFragment
`btnEval` → `viewModel.evaluate(fen)`.
Two `TextView` show engine evaluations, third — difference.
