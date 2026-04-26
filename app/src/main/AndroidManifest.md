# AndroidManifest.xml

Declaration of components and permissions for the Chess Royale Android application.

## Permissions

| Permission | Why |
|-----------|-------|
| `INTERNET` | FastAPI backend (profiles, puzzles, PGN import) + NNUE download |
| `ACCESS_NETWORK_STATE` | Offline-first: check network before backend request |
| `FOREGROUND_SERVICE` | Background analysis (EngineService) if user enabled the option |
| `POST_NOTIFICATIONS` | ForegroundService notification (Android 13+) |

## Components

### `ChessRoyaleApp`
Application class. Initialization point for Hilt DI and EngineBootstrapper.

### `MainActivity`
The only Activity. Hosts Navigation Component with 5 fragments (Play, Analysis, Sensei, Puzzles, Profile). `windowSoftInputMode=adjustResize` — keyboard does not overlap the board.

### `EngineService`
ForegroundService for background analysis. Starts only if user enabled "Background Analysis" in settings. `foregroundServiceType=dataSync` — category for long-running computations without UI.

## android:hardwareAccelerated

`true` — accelerates rendering of `ChessBoardView` (Canvas) and animations (confetti, MotionLayout).
