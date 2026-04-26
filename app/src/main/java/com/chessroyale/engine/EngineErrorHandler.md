# EngineErrorHandler.kt

Classification of engine errors and recovery strategies. Stateless object.

## Object `EngineErrorHandler`

### Sealed class `EngineError`

| Type | Fields | When occurs |
|-----|------|----------------|
| `BinaryNotFound` | `path` | File not found in filesDir |
| `NotExecutable` | `path` | No +x bit (forgot setExecutable) |
| `ProcessCrash` | `exitCode` | `process.exitValue()` returned non-zero code |
| `Hang` | `silentMs` | Watchdog triggered by timeout |
| `PipeBroken` | `cause: IOException` | Writing to stdin failed |
| `ProtocolError` | `unexpectedLine` | Engine responded with non-UCI string |
| `StartupTimeout` | `command` | `uci` or `isready` didn't get response in 10 sec |
| `OutOfMemory` | `message` | OOM on startup (too big Hash) |

### Sealed class `Recovery`

| Type | Action |
|-----|---------|
| `Retry(attempts, delayMs, userMessage)` | Restart engine N times with delay |
| `Degrade(userMessage, action)` | Reduce parameters and continue |
| `Fatal(userMessage)` | Show error to user, stop |

---

### `handle(error) → Recovery`
Mapping error → recovery strategy:
- `BinaryNotFound`, `NotExecutable`, `ProtocolError` → `Fatal` (cannot fix without reinstall)
- `ProcessCrash`, `Hang`, `PipeBroken`, `StartupTimeout` → `Retry`
- `OutOfMemory` → `Degrade` (reduce Hash)

### `validate(path) → EngineError?`
Pre-start check: file exists, executable, not empty.
Call in `EngineManager.startup()` before `ProcessBuilder.start()`.
Returns `null` if all ok.
