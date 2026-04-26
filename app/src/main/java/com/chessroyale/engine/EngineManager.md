# EngineManager.kt

Управляет одним UCI-процессом движка: жизненный цикл, handshake, отправка команд, получение результатов.

## Class `EngineManager`

Один экземпляр на движок. Создаётся через `DualEngineController` (Hilt).

### State machine

```
Idle → Starting → Ready → Searching → Stopping → Stopped
                                              ↘
                   ↗ (auto-restart, max 3)   Error
```

| Состояние | Описание |
|-----------|---------|
| `Idle` | Процесс не запущен |
| `Starting` | `ProcessBuilder` запущен, ждём `uciok` + `readyok` |
| `Ready` | Handshake завершён, принимает команды |
| `Searching` | Отправлен `go`, ждём `bestmove` |
| `Stopping` | Отправлен `quit`, ждём завершения процесса |
| `Stopped` | Процесс завершён штатно |
| `Error(reason)` | Краш / таймаут / broken pipe |

---

### Потоки данных

#### `infoFlow: Flow<UCIParser.InfoLine>`
Непрерывный поток info-строк во время расчёта. Подписываться в ViewModel для отображения глубины/оценки/PV в реальном времени.

#### `bestMoveFlow: Flow<UCIParser.BestMove>`
Эмиттит ровно одно значение после каждого `go depth N` — лучший ход движка.

Оба Flow питаются из `outputChannel: Channel<String>(200)` — буфер на 200 строк.

---

### `startup()`
1. Валидация бинаря через `EngineErrorHandler.validate()`
2. `ProcessBuilder(enginePath).redirectErrorStream(true).start()`
3. Запуск корутин: `readStdout()`, `watchExit()`
4. UCI handshake: `uci` → await `uciok` (10 сек)
5. Массовая отправка `setoption` из `EngineSettingsStore.getAll()`
6. `isready` → await `readyok` (5 сек)
7. `watchdog.start()`, `restartAttempts = 0`, `_state = Ready`

### `sendGo(fen, depth, movetime, skillLevel)`
Требует `state == Ready`. Отправляет `position fen {fen}`, затем `go depth N` или `go movetime N`. Опционально — `setoption name Skill Level value N` (только Alexander).

### `stop()`
Отправляет `stop` — прерывает расчёт. Движок вернёт `bestmove` с лучшим найденным ходом на текущий момент.

### `applyOption(name, value)`
Сохраняет в `EngineSettingsStore` и немедленно отправляет `setoption` живому движку. Вызывается из Settings UI.

### `shutdown()`
`stop` → `quit` → ждём 250 мс → `destroyForcibly()`. Cancels scope + закрывает `outputChannel`.

### `handleError(error)` (private)
Получает `Recovery` от `EngineErrorHandler`. `Retry` → перезапуск с задержкой (макс 3 попытки). `Fatal` → `state = Error`. `Degrade` → применяет fallback-действие.

### `awaitLine(predicate, timeoutMs, command)` (private)
Читает из `outputChannel` до тех пор, пока строка не пройдёт предикат (`isUciOk`, `isReadyOk`). `withTimeout` бросает исключение при таймауте.

## Потоки (threading)

| Корутина | Dispatcher | Назначение |
|---------|------------|-----------|
| `readStdout` | `Dispatchers.IO` | Блокирующий `readLine()` из stdout |
| `watchExit` | `Dispatchers.IO` | `process.waitFor()` — ждёт завершения |
| `watchdog` | `Dispatchers.IO` | Таймер проверки активности |
| `infoFlow` / `bestMoveFlow` | `Dispatchers.Default` | Парсинг строк |
