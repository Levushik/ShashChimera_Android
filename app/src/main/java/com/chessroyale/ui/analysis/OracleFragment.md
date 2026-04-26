# OracleFragment.kt + OracleViewModel.kt

AI Oracle — параллельный анализ позиции двумя движками с вердиктом о расхождении оценок.
Портирует `cross_eval()` из `backend/engine/alexander_wrapper.py`.

## OracleState

| Поле | Описание |
|------|----------|
| `fen` | Анализируемая позиция |
| `alexanderScore` | Оценка Alexander (формат: `"+1.20"`) |
| `shashChessScore` | Оценка ShashChess |
| `verdict` | Интерпретация расхождения |
| `bestMove` | Лучший ход по Alexander |
| `isAnalyzing` | Флаг анализа (ProgressBar) |

## Fragment Binding

- `etFen` — ввод FEN
- `btnAsk` → `viewModel.consult(fen)`
- `chessBoardView` — отображение позиции
- `tvAlexScore`, `tvShashScore`, `tvVerdict`, `tvBestMove`
- `progressOracle` — `VISIBLE` при `isAnalyzing`

## ViewModel: `consult(fen)`

Два `async` блока параллельно:
1. `senseiBridge.analyze(fen, depth=18)` → `alexScore + alexBest`
2. `analysisBridge.analyze(fen, depth=22)` → `shashScore`

`buildVerdict(diff)`:
- `diff < 0.1` → "Engines agree"
- `diff < 0.5` → "Minor disagreement — positional nuance"
- `diff < 1.5` → "Significant gap — possible tactical sequence"
- `diff >= 1.5` → "Major split — deep calculation required"
