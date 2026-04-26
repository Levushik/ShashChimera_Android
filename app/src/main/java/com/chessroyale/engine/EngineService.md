# EngineService.kt

ForegroundService to keep engines alive when app is in background. Starts **only** if user enabled "Background Analysis" in settings.

## Class `EngineService`

`@AndroidEntryPoint` — Hilt injects `DualEngineController`.

---

### `onStartCommand(intent, flags, startId)`
- If `action == ACTION_STOP` → `stopSelf()`
- Else → `startForeground(NOTIF_ID, notification)` + `START_STICKY`

Engines **does not start** — they are already started via `DualEngineController.initialize()` in `Application.onCreate()`. Service only prevents Android from killing the process.

### `onDestroy()`
Calls `dualEngine.pause()` — stops calculation, but does not kill engine processes.

### `buildNotification(text) → Notification`
Persistent notification with "Stop" button (PendingIntent → `ACTION_STOP`).
Tap on notification → opens `MainActivity`.

### `createNotificationChannel()`
Creates channel `"engine_channel"` with `IMPORTANCE_LOW` (no sound). Mandatory for Android 8.0+.

---

## When NOT to use Service

In normal mode (background analysis disabled) — engines managed via `DualEngineController` directly from Activity lifecycle (`onPause` → `pause()`, `onResume` → `resume()`). Service not needed and not started.

## Constants

| Constant | Value | Purpose |
|-----------|---------|-----------|
| `NOTIF_ID` | 1001 | ID of ForegroundService notification |
| `CHANNEL_ID` | `"engine_channel"` | NotificationChannel ID |
| `ACTION_STOP` | `"...STOP"` | Intent action to stop Service |
