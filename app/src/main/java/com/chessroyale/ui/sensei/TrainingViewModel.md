# TrainingViewModel.kt

ViewModel для тренировки позиций. Студент ищет лучший ход Alexander в заданной позиции.
Портирует `evaluate_student_move()` из `backend/engine/alexander_wrapper.py`.

## TrainingState

| Поле | Описание |
|------|----------|
| `fen` | Текущая позиция |
| `taskDescription` | Задание для студента |
| `feedback` | Результат попытки |
| `bestMove` | Лучший ход (показывается после решения или 3 попыток) |
| `solved` | Студент нашёл лучший ход |
| `attempts` | Число попыток (макс. 3) |

## Методы

### `loadPosition(index)`
Загружает позицию из `positions[]`, сбрасывает состояние, запускает `fetchBestMove(fen)`.

### `fetchBestMove(fen)`
`senseiBridge.analyze(fen, depth=18)` → `pv[0]` → `engineBestMove` (хранится в VM).

### `onStudentMove(uci)`
Сравнивает с `engineBestMove`:
- Совпало → `solved=true`, `feedback="Correct!"`
- 3 попытки → `feedback="The best move was: <move>"`
- Иначе → `feedback="Try again (N/3)"`

### `loadNext()`
Переходит к следующей позиции по кольцу.

## Позиции

5 предустановленных позиций (FEN + описание задания). Расширяется через `positions`.

## Движок

Только `senseiBridge` (Alexander, depth=18).
