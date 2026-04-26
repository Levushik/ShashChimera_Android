# CrossEvalFragment.kt + CrossEvalViewModel.kt

Сравнение оценки Alexander (сенсей) vs ShashChess (анализ) на одной позиции.

## CrossEvalViewModel

### `evaluate(fen)`
Запускает оба движка параллельно на глубину 18. Собирает по одной `InfoLine` от каждого, считает `diff = alexander - shashchess`.

### `CrossEvalState`
`alexanderScore`, `shashchessScore` (строка "0.42" или "…"), `diff` (дельта).

## CrossEvalFragment
`btnEval` → `viewModel.evaluate(fen)`.
Два `TextView` показывают оценки движков, третий — разницу.
