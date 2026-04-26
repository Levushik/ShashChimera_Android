# EngineSettingsStore.kt

Singleton storage for UCI options for Alexander and ShashChess. Backend — SharedPreferences.

## Class `EngineSettingsStore`

Hilt `@Singleton`, injected into `EngineManager`.

### Key format
`"{engineId}__{optionName}"` — for example `"alexander__Hash"`, `"shashchess__Threads"`.

### Default values

| Engine | Option | Default |
|--------|-------|--------|
| alexander | Hash | 64 |
| alexander | Threads | 2 |
| alexander | Skill Level | 10 |
| alexander | EvalFile | filesDir/networks/nn-*.nnue |
| alexander | Avatar File | filesDir/avatars/medium.avt |
| alexander | Experience File | filesDir/profiles/experience.exp |
| shashchess | Hash | 128 |
| shashchess | Threads | 2 |
| shashchess | EvalFile | filesDir/networks/nn-*.nnue |

---

### `set(engineId, key, value)`
Saves UCI option value. Called from UI settings and applied to live engine via `setoption`.

### `get(engineId, key) → String`
Reads value. If not in SharedPreferences — returns default from `defaults`. Never returns `null`.

### `getAll(engineId) → Map<String, String>`
Returns all engine options: defaults overwritten by saved values.
Used in `EngineManager.startup()` for bulk `setoption` sending.

### `reset(engineId)`
Deletes all engine keys from SharedPreferences → on next `getAll()` returns defaults.

### `assetVersion: String`
Version of extracted assets (binaries, NNUE, avatars). `EngineBootstrapper` compares with constant `CURRENT_VERSION` — if differs, overwrites files.
