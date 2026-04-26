# GuidedGameFragment.kt

Партия под руководством сенсея. Студент делает ходы, Alexander оценивает и даёт подсказки.
Портирует `guided_move()` + `generate_hint()` из `backend/engine/alexander_wrapper.py`.

## Binding

`FragmentGuidedGameBinding` с полями:
- `chessBoardView` — интерактивная доска; `onMoveSelected` → `viewModel.onStudentMove(uci)`
- `btnHint` — запрос подсказки → `viewModel.requestHint()`
- `tvHint` — текст подсказки от Alexander
- `tvFeedback` — оценка последнего хода (excellent / inaccuracy / mistake)
- `tvScore` — текущий eval в пешках

## Flow: `guidedState`

Собирает `GuidedGameViewModel.GuidedState`:
- `fen` → `chessBoardView.setPosition(fen)`
- `hintText` → `tvHint.text`
- `feedback` → `tvFeedback.text`
- `scoreText` → `tvScore.text`

## Lifecycle

`repeatOnLifecycle(STARTED)` — flow активен только при видимом фрагменте.
