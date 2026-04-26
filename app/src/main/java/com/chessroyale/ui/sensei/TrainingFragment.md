# TrainingFragment.kt

Тренировка позиций. Студент ищет лучший ход Alexander (до 3 попыток).

## Binding

`FragmentTrainingBinding`:
- `chessBoardView` — доска; `onMoveSelected` → `viewModel.onStudentMove(uci)`
- `btnNextPosition` — следующая позиция; активна после решения или 3 попыток
- `tvTask` — описание задания
- `tvFeedback` — результат попытки
- `tvBestMove` — лучший ход (видим после решения)

## Flow: `trainingState`

Обновляет все binding-поля. `btnNextPosition.isEnabled = solved || attempts >= 3`.
