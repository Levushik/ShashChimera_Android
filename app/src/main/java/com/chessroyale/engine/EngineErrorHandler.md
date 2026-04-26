# EngineErrorHandler.kt

Классификация ошибок движка и стратегии восстановления. Stateless object.

## Object `EngineErrorHandler`

### Sealed class `EngineError`

| Тип | Поля | Когда возникает |
|-----|------|----------------|
| `BinaryNotFound` | `path` | Файл не найден в filesDir |
| `NotExecutable` | `path` | Нет бита +x (забыли setExecutable) |
| `ProcessCrash` | `exitCode` | `process.exitValue()` вернул ненулевой код |
| `Hang` | `silentMs` | Watchdog сработал по таймауту |
| `PipeBroken` | `cause: IOException` | Запись в stdin упала |
| `ProtocolError` | `unexpectedLine` | Движок ответил не UCI-строкой |
| `StartupTimeout` | `command` | `uci` или `isready` не получили ответ за 10 сек |
| `OutOfMemory` | `message` | OOM при запуске (слишком большой Hash) |

### Sealed class `Recovery`

| Тип | Действие |
|-----|---------|
| `Retry(attempts, delayMs, userMessage)` | Перезапустить движок N раз с задержкой |
| `Degrade(userMessage, action)` | Снизить параметры и продолжить |
| `Fatal(userMessage)` | Показать ошибку пользователю, остановиться |

---

### `handle(error) → Recovery`
Маппинг ошибки → стратегия восстановления:
- `BinaryNotFound`, `NotExecutable`, `ProtocolError` → `Fatal` (не исправить без переустановки)
- `ProcessCrash`, `Hang`, `PipeBroken`, `StartupTimeout` → `Retry`
- `OutOfMemory` → `Degrade` (уменьшить Hash)

### `validate(path) → EngineError?`
Предстартовая проверка: файл существует, исполняемый, не пустой.
Вызывать в `EngineManager.startup()` до `ProcessBuilder.start()`.
Возвращает `null` если всё ок.
