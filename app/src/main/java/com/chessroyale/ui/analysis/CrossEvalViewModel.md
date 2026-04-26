# CrossEvalViewModel.kt

ViewModel для кросс-оценки позиции двумя движками параллельно.

## CrossEvalState

| Поле | Описание |
|------|----------|
| `fen` | Анализируемая позиция |
| `alexanderScore` | Оценка Alexander |
| `shashChessScore` | Оценка ShashChess |
| `diff` | Разница оценок |
| `isAnalyzing` | Флаг анализа |

## Методы

### `evaluate(fen)`
Два параллельных `launch`:
- `senseiBridge.analyze(fen, depth=18)` → `alexanderScore`
- `analysisBridge.analyze(fen, depth=22)` → `shashChessScore`

После обоих: `diff = abs(alex - shash)`, обновляет `_crossEvalState`.

### `updateState()`
Вызывается когда оба результата готовы (через `CompletableDeferred` или счётчик).
