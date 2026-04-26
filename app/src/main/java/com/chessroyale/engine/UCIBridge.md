# UCIBridge.kt

Высокоуровневый фасад над `EngineManager`. Скрывает UCI-детали, предоставляет методы уровня задач (analyze, getMove, hint). Портирует логику из `backend/engine/alexander_wrapper.py`.

## Class `UCIBridge`

Принимает `EngineManager` в конструктор. Создаётся в `DualEngineController`.

---

### Потоки данных

#### `analysisFlow: Flow<UCIParser.InfoLine>`
Проброс `manager.infoFlow`. Все info-строки во время расчёта.

#### `bestMoveFlow: Flow<UCIParser.BestMove>`
Проброс `manager.bestMoveFlow`. Один элемент после каждого `go`.

#### `topLineFlow: Flow<UCIParser.InfoLine>`
Фильтр `analysisFlow` по `multipv == 1` — только основная линия. Для отображения текущего лучшего хода в UI.

---

### `analyze(fen, depth)`
Запускает расчёт на глубину `depth`. Результаты — в `analysisFlow`/`bestMoveFlow`.

### `analyzeMultiPV(fen, depth, lines)`
Устанавливает `setoption MultiPV N`, затем `go depth`. Используется в `AnalysisFragment` для показа нескольких линий.

### `getMove(fen, movetime)`
Расчёт за ограниченное время (мс). Для игрового режима — противник думает N секунд.

### `getSenseiMove(fen, difficulty)`
Портирует `guided_move()` из `alexander_wrapper.py`.
Маппинг difficulty → `DifficultyParams(depth, skillLevel)` через `DIFFICULTY_MAP`.
Устанавливает `Skill Level` и запускает `go depth`.

### `stopAnalysis()`
Проброс `manager.stop()`.

### `setAvatar(avatarFileName)`
`setoption Avatar File value {path}` — меняет личность Alexander (файл `.avt`).

---

### `DIFFICULTY_MAP`
Таблица сложности — идентична `backend/engine/alexander_wrapper.py`:

| Уровень | depth | skillLevel |
|---------|-------|-----------|
| beginner | 5 | 3 |
| easy | 8 | 6 |
| medium | 12 | 10 |
| hard | 16 | 14 |
| expert | 20 | 18 |
