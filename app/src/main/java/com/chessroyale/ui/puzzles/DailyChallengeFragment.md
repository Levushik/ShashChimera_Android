# DailyChallengeFragment.kt + DailyChallengeViewModel.kt

Ежедневное задание — тактическая задача дня. Загружается с FastAPI (TODO) или статическая демо-задача.

## ChallengeState

| Поле | Описание |
|------|----------|
| `fen` | Позиция задачи |
| `title` | Заголовок ("Daily Challenge — Mate in 1") |
| `solution` | Правильный ход (UCI) |
| `feedback` | Correct / Wrong |
| `hint` | Подсказка от Alexander |
| `solved` | Задача решена |

## Fragment Binding

- `chessBoardView` — `onMoveSelected` → `viewModel.onMove(uci)`
- `btnHint` — `viewModel.requestHint()`; disabled при `solved`
- `tvTitle`, `tvFeedback`, `tvHint`

## ViewModel

### `loadDailyChallenge()`
Сейчас: статическая демо-позиция. TODO: `retrofit.getDailyPuzzle()` → `_challengeState`.

### `onMove(uci)`
Сравнивает с `solution`. `feedback = "Correct!"` или `"Wrong move. Try again."`.

### `requestHint()`
`senseiBridge.analyze(fen, depth=10)` → `pv[0]` → `hint`.
