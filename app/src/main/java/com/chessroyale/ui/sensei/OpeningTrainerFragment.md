# OpeningTrainerFragment.kt

Тренировка 6 дебютов. Spinner → выбор дебюта, доска → ввод ходов, прогресс-счётчик.

## Binding

`FragmentOpeningTrainerBinding`:
- `spinnerOpening` — выбор дебюта (6 пунктов из `viewModel.getOpeningNames()`)
- `chessBoardView` — доска; `onMoveSelected` → `viewModel.onStudentMove(uci)`
- `btnReset` — сброс текущего дебюта
- `tvProgress` — `"N / total"` (сделано / всего ходов)
- `tvFeedback` — Correct / Wrong + ожидаемый ход; зелёный при `completed`

## Spinner

`ArrayAdapter<String>` с `simple_spinner_item`. `onItemSelected` → `viewModel.selectOpening(pos)`.

## Flow: `openingState`

`chessBoardView.setPosition(fen)` + обновление `tvProgress` + `tvFeedback`.
При `completed`: цвет `eval_excellent` (`#4CAF50`).
