# RadarViewModel.kt

ViewModel для Radar chart — профиль студента по 6 параметрам.
Портирует `analyse_student_profile()` из `backend/engine/alexander_wrapper.py`.

## Параметры (оси радара)

| Параметр | Что оценивается |
|----------|-----------------|
| `tactics` | Нахождение тактических ударов |
| `endgame` | Игра в эндшпиле |
| `opening` | Знание дебютной теории |
| `positional` | Позиционное понимание |
| `calculation` | Точность расчёта |
| `consistency` | Стабильность игры |

Шкала: 0–100.

## RadarState

Все 6 параметров (`Float`, 0–100), `gamesAnalyzed`, `isLoading`.

## Методы

### `analyzeGame(pgn)`
1. Парсит PGN → список FEN + UCI ходов (TODO: `chesslib`).
2. Для каждого хода: `analyze(fen, depth=15)` → bestEval + evalLoss.
3. Классифицирует ходы по категориям (тактика, позиция, дебют, эндшпиль).
4. Усредняет по всем партиям → обновляет `scores` map → `radarState`.

Текущая реализация: заглушка с random-значениями.

### `loadDemo()`
Предустановленные значения для первого отображения (без партий).

## Хранение

`scores` — `Map<String, MutableList<Double>>` — накапливается в памяти VM.
Для persistence: сериализовать в SharedPreferences или Room.
