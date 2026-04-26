# GameFragment.kt

Экран активной шахматной партии. Связывает `ChessBoardView` с `GameViewModel`.

## Class `GameFragment`

Shared ViewModel через `activityViewModels()` — тот же инстанс что в `GameSetupFragment`.

### `onViewCreated`

**`chessBoardView.onMoveSelected`** — callback при ходе пользователя → `viewModel.onPlayerMove(from, to)`.

**`viewModel.gameState.collect`** (с `repeatOnLifecycle(STARTED)`):
- `setPosition(fen)` — обновляет доску
- `setLastMove()` — подсвечивает последний ход
- `flip()` — переворачивает доску если играем за чёрных
- `engineThinkingBar.visibility` — ProgressBar пока движок думает
- `tvStatus.text` — "Your move" / "Engine thinking…" / результат партии
- При `gameOver = true` → `navigate(action_game_to_result)`
