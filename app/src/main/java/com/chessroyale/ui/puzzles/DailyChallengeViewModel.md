# DailyChallengeViewModel.kt

ViewModel для ежедневного задания. Загружает задачу дня с FastAPI backend (TODO).

## ChallengeState

| Поле | Описание |
|------|----------|
| `fen` | Позиция задачи |
| `title` | "Daily Challenge — Mate in 1" |
| `solution` | Правильный ход (UCI) |
| `feedback` | "Correct!" / "Wrong move. Try again." |
| `hint` | Подсказка от Alexander (`senseiBridge.analyze`) |
| `solved` | Задача решена |

## Методы

### `loadDailyChallenge()`
TODO: `retrofit.getDailyPuzzle()`. Сейчас: статическая позиция (мат в 1).

### `onMove(uci)`
`uci == solution` → `solved=true`, `feedback="Correct!"`. Иначе: "Wrong move. Try again."

### `requestHint()`
`senseiBridge.analyze(fen, depth=10)` → `pv[0]` → `hint`. Кнопка Hint disabled при `solved`.
