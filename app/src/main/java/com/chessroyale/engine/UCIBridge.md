# UCIBridge.kt

High-level facade over `EngineManager`. Hides UCI details, provides task-level methods (analyze, getMove, hint). Ports logic from `backend/engine/alexander_wrapper.py`.

## Class `UCIBridge`

Takes `EngineManager` in constructor. Created in `DualEngineController`.

---

### Data flows

#### `analysisFlow: Flow<UCIParser.InfoLine>`
Passes through `manager.infoFlow`. All info lines during calculation.

#### `bestMoveFlow: Flow<UCIParser.BestMove>`
Passes through `manager.bestMoveFlow`. One element after each `go`.

#### `topLineFlow: Flow<UCIParser.InfoLine>`
Filter `analysisFlow` by `multipv == 1` — only main line. For displaying current best move in UI.

---

### `analyze(fen, depth)`
Starts calculation at depth `depth`. Results — in `analysisFlow`/`bestMoveFlow`.

### `analyzeMultiPV(fen, depth, lines)`
Sets `setoption MultiPV N`, then `go depth`. Used in `AnalysisFragment` for showing multiple lines.

### `getMove(fen, movetime)`
Calculation for limited time (ms). For game mode — opponent thinks N seconds.

### `getSenseiMove(fen, difficulty)`
Ports `guided_move()` from `alexander_wrapper.py`.
Mapping difficulty → `DifficultyParams(depth, skillLevel)` via `DIFFICULTY_MAP`.
Sets `Skill Level` and runs `go depth`.

### `stopAnalysis()`
Passes through `manager.stop()`.

### `setAvatar(avatarFileName)`
`setoption Avatar File value {path}` — changes Alexander personality (`.avt` file).

---

### `DIFFICULTY_MAP`
Difficulty table — identical to `backend/engine/alexander_wrapper.py`:

| Level | depth | skillLevel |
|---------|-------|-----------|
| beginner | 5 | 3 |
| easy | 8 | 6 |
| medium | 12 | 10 |
| hard | 16 | 14 |
| expert | 20 | 18 |
