# EngineService.kt

ForegroundService для удержания движков живыми когда приложение в фоне. Запускается **только** если пользователь включил «Background Analysis» в настройках.

## Class `EngineService`

`@AndroidEntryPoint` — Hilt инжектирует `DualEngineController`.

---

### `onStartCommand(intent, flags, startId)`
- Если `action == ACTION_STOP` → `stopSelf()`
- Иначе → `startForeground(NOTIF_ID, notification)` + `START_STICKY`

Движки **не запускает** — они уже запущены через `DualEngineController.initialize()` в `Application.onCreate()`. Service только предотвращает kill процесса Android'ом.

### `onDestroy()`
Вызывает `dualEngine.pause()` — останавливает расчёт, но не убивает процессы движков.

### `buildNotification(text) → Notification`
Persistent notification с кнопкой «Стоп» (PendingIntent → `ACTION_STOP`).
Тап на уведомление → открывает `MainActivity`.

### `createNotificationChannel()`
Создаёт канал `"engine_channel"` с `IMPORTANCE_LOW` (нет звука). Обязательно для Android 8.0+.

---

## Когда НЕ использовать Service

В обычном режиме (фоновый анализ выключен) — движки управляются через `DualEngineController` напрямую из Activity lifecycle (`onPause` → `pause()`, `onResume` → `resume()`). Service не нужен и не запускается.

## Константы

| Константа | Значение | Назначение |
|-----------|---------|-----------|
| `NOTIF_ID` | 1001 | ID уведомления ForegroundService |
| `CHANNEL_ID` | `"engine_channel"` | NotificationChannel ID |
| `ACTION_STOP` | `"...STOP"` | Intent action для остановки Service |
