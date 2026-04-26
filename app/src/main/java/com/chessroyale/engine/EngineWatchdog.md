# EngineWatchdog.kt

Engine hang detector by output timeout. Independent of EngineManager — pure class.

## Class `EngineWatchdog`

One instance per engine. Created inside `EngineManager`.

### Constructor
| Parameter | Type | Description |
|----------|-----|---------|
| `engineId` | `String` | For logs |
| `timeoutMs` | `Long` | Silence > N ms → hang. Default: 30,000 |
| `onHang` | `suspend () -> Unit` | Callback on hang (usually `restartEngine()`) |

---

### `start(scope)`
Starts coroutine on `Dispatchers.IO`. Every 5 sec checks `System.currentTimeMillis() - lastOutputTime`. If > `timeoutMs` → calls `onHang()` and stops.

Call **after** successful `readyok` — not earlier. During handshake engine may be silent.

### `reset()`
Updates `lastOutputTime`. Called in `UCIBridge` on each received line.
`@Volatile` — safe from multiple threads.

### `stop()`
Cancels coroutine, sets `active = false`. Called on normal `EngineManager.shutdown()` so watchdog doesn't restart already stopped engine.

## Detection logic

```
every 5 sec:
  if active && (now - lastOutputTime) > 30_000:
    → Log.w "Hang detected"
    → active = false (prevents repeated call)
    → onHang()
    → break
```
