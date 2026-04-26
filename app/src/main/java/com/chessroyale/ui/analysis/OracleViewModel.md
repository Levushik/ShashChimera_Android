# OracleViewModel.kt

ViewModel для AI Oracle — параллельный анализ двумя движками с вердиктом о расхождении.
Портирует `cross_eval()` из `backend/engine/alexander_wrapper.py`.

## OracleState

| Поле | Описание |
|------|----------|
| `fen` | Анализируемая позиция |
| `alexanderScore` | Форматированная оценка Alexander |
| `shashChessScore` | Форматированная оценка ShashChess |
| `verdict` | Интерпретация расхождения (4 уровня) |
| `bestMove` | Лучший ход по Alexander |
| `isAnalyzing` | Флаг анализа |

## `consult(fen)`

Два `async` параллельно:
1. `senseiBridge.analyze(fen, depth=18)` → `alexScore` + `alexBest`
2. `analysisBridge.analyze(fen, depth=22)` → `shashScore`

### `buildVerdict(diff)`
| Diff | Вердикт |
|------|---------|
| `< 0.1` | "Engines agree" |
| `< 0.5` | "Minor disagreement — positional nuance" |
| `< 1.5` | "Significant gap — possible tactical sequence" |
| `>= 1.5` | "Major split — deep calculation required" |
