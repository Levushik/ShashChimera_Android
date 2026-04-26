# EngineManager.kt

Manages one UCI engine process: lifecycle, handshake, sending commands, receiving results.

## Class `EngineManager`

One instance per engine. Created via `DualEngineController` (Hilt).

### State machine

```
Idle → Starting → Ready → Searching → Stopping → Stopped
                                              ↘
                   ↗ (auto-restart, max 3)   Error
```

| State | Description |
|-----------|---------|
| `Idle` | Process not started |
| `Starting` | `ProcessBuilder` started, waiting for `uciok` + `readyok` |
| `Ready` | Handshake completed, accepts commands |
| `Searching` | Sent `go`, waiting for `bestmove` |
| `Stopping` | Sent `quit`, waiting for process completion |
| `Stopped` | Process completed normally |
| `Error(reason)` | Crash / timeout / broken pipe |

---

### Data flows

#### `infoFlow: Flow<UCIParser.InfoLine>`
Continuous stream of info lines during calculation. Subscribe in ViewModel to display depth/evaluation/PV in real time.

#### `bestMoveFlow: Flow<UCIParser.BestMove>`
Emits exactly one value after each `go depth N` — engine's best move.

Both Flow fed from `outputChannel: Channel<String>(200)` — buffer of 200 lines.

---

### `startup()`
1. Binary validation via `EngineErrorHandler.validate()`
2. `ProcessBuilder(enginePath).redirectErrorStream(true).start()`
3. Start coroutines: `readStdout()`, `watchExit()`
4. UCI handshake: `uci` → await `uciok` (10 sec)
5. Bulk send `setoption` from `EngineSettingsStore.getAll()`
6. `isready` → await `readyok` (5 sec)
7. `watchdog.start()`, `restartAttempts = 0`, `_state = Ready`

### `sendGo(fen, depth, movetime, skillLevel)`
Requires `state == Ready`. Sends `position fen {fen}`, then `go depth N` or `go movetime N`. Optionally — `setoption name Skill Level value N` (Alexander only).

### `stop()`
Sends `stop` — interrupts calculation. Engine will return `bestmove` with best found move at current moment.

### `applyOption(name, value)`
Saves in `EngineSettingsStore` and immediately sends `setoption` to live engine. Called from Settings UI.

### `shutdown()`
`stop` → `quit` → wait 250 ms → `destroyForcibly()`. Cancels scope + closes `outputChannel`.

### `handleError(error)` (private)
Receives `Recovery` from `EngineErrorHandler`. `Retry` → restart with delay (max 3 attempts). `Fatal` → `state = Error`. `Degrade` → applies fallback action.

### `awaitLine(predicate, timeoutMs, command)` (private)
Reads from `outputChannel` until line passes predicate (`isUciOk`, `isReadyOk`). `withTimeout` throws exception on timeout.

## Threads (threading)

| Coroutine | Dispatcher | Purpose |
|---------|------------|-----------|
| `readStdout` | `Dispatchers.IO` | Blocking `readLine()` from stdout |
| `watchExit` | `Dispatchers.IO` | `process.waitFor()` — waits for completion |
| `watchdog` | `Dispatchers.IO` | Activity check timer |
| `infoFlow` / `bestMoveFlow` | `Dispatchers.Default` | String parsing |
