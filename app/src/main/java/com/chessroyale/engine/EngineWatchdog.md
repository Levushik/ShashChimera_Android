# EngineWatchdog.kt

Детектор зависания движка по таймауту вывода. Не зависит от EngineManager — чистый класс.

## Class `EngineWatchdog`

Один экземпляр на движок. Создаётся внутри `EngineManager`.

### Конструктор
| Параметр | Тип | Описание |
|----------|-----|---------|
| `engineId` | `String` | Для логов |
| `timeoutMs` | `Long` | Молчание > N мс → зависание. Дефолт: 30 000 |
| `onHang` | `suspend () -> Unit` | Callback при зависании (обычно `restartEngine()`) |

---

### `start(scope)`
Запускает корутину на `Dispatchers.IO`. Каждые 5 сек проверяет `System.currentTimeMillis() - lastOutputTime`. Если > `timeoutMs` → вызывает `onHang()` и останавливается.

Вызывать **после** успешного `readyok` — не раньше. Во время handshake движок может молчать.

### `reset()`
Обновляет `lastOutputTime`. Вызывается в `UCIBridge` при каждой полученной строке.
`@Volatile` — безопасен из нескольких потоков.

### `stop()`
Отменяет корутину, выставляет `active = false`. Вызывается при штатном `EngineManager.shutdown()` чтобы watchdog не запустил перезапуск уже остановленного движка.

## Логика детектирования

```
каждые 5 сек:
  если active && (now - lastOutputTime) > 30_000:
    → Log.w "Hang detected"
    → active = false (предотвращает повторный вызов)
    → onHang()
    → break
```
