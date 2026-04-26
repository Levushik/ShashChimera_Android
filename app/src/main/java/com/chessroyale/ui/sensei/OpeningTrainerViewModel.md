# OpeningTrainerViewModel.kt

ViewModel для тренировки дебютов. Студент воспроизводит теоретическую последовательность ход за ходом.

## Openings (6 дебютов)

| # | Название | Ходов |
|---|----------|-------|
| 0 | Ruy Lopez | 5 |
| 1 | Sicilian Defence | 7 |
| 2 | Queen's Gambit | 3 |
| 3 | King's Indian Defence | 8 |
| 4 | French Defence | 4 |
| 5 | Caro-Kann Defence | 5 |

## OpeningState

| Поле | Описание |
|------|----------|
| `fen` | Текущая позиция |
| `openingName` | Название дебюта |
| `progress` | Сделано ходов |
| `total` | Всего ходов в теории |
| `feedback` | Correct / Wrong + ожидаемый ход |
| `completed` | Дебют пройден полностью |

## Методы

### `selectOpening(index)`
Сбрасывает доску, устанавливает `currentOpening`, инициализирует `OpeningState`.

### `onStudentMove(uci)`
Сравнивает с `opening.moves[progress]`:
- Совпало → `board.doMove(uci)`, `progress++`, проверка `completed`.
- Не совпало → `feedback="Wrong. Expected: <move>"`, позиция не меняется.

### `reset()`
Перезагружает текущий дебют с начала.

### `getOpeningNames()`
Список названий для UI (Spinner/RecyclerView).

## Движок

Alexander не используется — проверка идёт по статическому списку ходов.
