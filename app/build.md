# build.gradle (app)

Configuration of the Chess Royale Android module.

## Key parameters

| Parameter | Value | Reason |
|----------|----------|---------|
| `minSdk` | 26 | Android 8.0+; ProcessBuilder with `redirectErrorStream` is stable from API 26 |
| `targetSdk` | 34 | Android 14 |
| `abiFilters` | arm64-v8a, armeabi-v7a, x86_64 | arm64 — main, armv7 — compatibility, x86_64 — emulator |
| `noCompress` | .so, .nnue, .avt, .bin | Prohibit compression: files need to be read via `assets.open()` without unpacking to temp |
| `BASE_URL` debug | `http://10.0.2.2:8000` | Standard localhost for Android emulator |

## Dependencies

| Library | Purpose |
|-----------|-----------|
| `kotlinx-coroutines-android` | Flow + async for UCI bridge |
| `navigation-fragment-ktx` | 5-tab bottom navigation |
| `room` | Game history (SQLite) |
| `hilt-android` | DI — injects EngineManager into ViewModel |
| `retrofit2` + `gson` | HTTP to FastAPI backend |
| `MPAndroidChart` | Radar chart (student profile), rating graph, donut |
| `chesslib` | Move validation, FEN/PGN parsing, legal move generation |
| `glide` | Loading user avatars |

## buildConfigField BASE_URL

In debug — `10.0.2.2:8000` (emulator sees host machine localhost via this IP).
In release — replace with real server before building APK.
