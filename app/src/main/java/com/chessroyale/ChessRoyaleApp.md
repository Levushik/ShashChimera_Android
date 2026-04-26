# ChessRoyaleApp.kt

Application-класс. Корень Hilt DI-графа. Точка инициализации движков.

## Class `ChessRoyaleApp`

`@HiltAndroidApp` — обязательная аннотация для Hilt. Генерирует `Hilt_ChessRoyaleApp`.

### `onCreate()`
Запускает `dualEngine.initialize()` на `Dispatchers.IO`:
1. `EngineBootstrapper.setup()` — извлекает бинари из APK если нужно
2. `alexander.startup()` и `shashchess.startup()` параллельно

Движки готовы к моменту когда пользователь открывает первый экран (обычно ~1–2 сек).

## Зависимости

`DualEngineController` инжектируется Hilt после `@HiltAndroidApp` обработки.
`MainScope()` — корутин-scope привязанный к жизни процесса (не Activity).
