# GameViewModel.kt

Логика игровой партии: ходы, проверка финала, запросы к движку. Hilt ViewModel.

## Class `GameViewModel`

`@HiltViewModel`. Получает `DualEngineController` через DI.

---

### `GameState`

| Поле | Тип | Описание |
|------|-----|---------|
| `fen` | `String` | Текущая FEN позиции |
| `playerSide` | `Side` | WHITE или BLACK |
| `difficulty` | `String` | beginner/easy/medium/hard/expert |
| `isPlayerTurn` | `Boolean` | Очередь хода |
| `gameOver` | `Boolean` | Партия завершена |
| `result` | `GameResult?` | WHITE_WINS / BLACK_WINS / DRAW |
| `lastMoveFrom/To` | `Square?` | Для подсветки последнего хода в `ChessBoardView` |
| `engineThinking` | `Boolean` | Показать индикатор думания движка |

---

### `startGame(playerSide, difficulty)`
Сбрасывает `Board` в начальную позицию, устанавливает `GameState`. Если `playerSide == BLACK` — сразу вызывает `requestEngineMove()`.

### `onPlayerMove(from, to)`
1. Валидирует ход через `board.legalMoves()`
2. `board.doMove(move)` — применяет
3. Обновляет `GameState` (isPlayerTurn=false, engineThinking=true)
4. `checkGameOver()` → если не конец → `requestEngineMove()`

### `requestEngineMove()` (private)
Подписывается на `analysisBridge.bestMoveFlow.take(1)` — ждёт ровно один лучший ход.
Затем вызывает `getSenseiMove(fen, difficulty)` — запускает расчёт ShashChess с учётом Skill Level.

### `applyEngineMove(uciMove)` (private)
Разбирает UCI-ход (`"e2e4"`), применяет к `Board`, обновляет FEN в `GameState`, передаёт `lastMove` для подсветки. `isPlayerTurn = true`.

### `checkGameOver()` (private)
`board.isMated` → победитель. `board.isDraw` → ничья. Обновляет `gameOver` и `result`.

### `engineBestMove: SharedFlow`
Поток лучших ходов от ShashChess — для опциональной стрелки-подсказки на доске.

### `onCleared()`
`stopAnalysis()` — останавливает расчёт при уходе с экрана.
