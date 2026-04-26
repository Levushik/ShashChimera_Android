# EngineBootstrapper.kt

Извлечение движков и ассетов из APK в `filesDir` при первом запуске или обновлении.

## Class `EngineBootstrapper`

Hilt `@Singleton`. Вызывается из `Application.onCreate()` на `Dispatchers.IO`.

---

### `setup()`
Точка входа. Сравнивает `settings.assetVersion` с `CURRENT_VERSION`.
- Совпадают → пропускает (файлы уже на месте)
- Отличаются → последовательно вызывает `extractEngines()`, `extractNetworks()`, `extractAvatars()`, `createProfilesDir()` → сохраняет новую версию

Версию нужно менять вручную в `CURRENT_VERSION` при изменении любого ассета.

### `enginePath(binaryName) → String`
Возвращает абсолютный путь к бинарю в `filesDir/engines/`. Используется `EngineManager` при запуске `ProcessBuilder`.

### `extractEngines()` (private)
1. Определяет ABI через `primaryAbi()`
2. Копирует `libalexander.so` и `libshashchess.so` из `assets/engines/{abi}/`
3. Вызывает `setExecutable(true, false)` — эквивалент `chmod 755`, **без root**

### `extractNetworks()` (private)
Копирует `nn-37f18f62d772.nnue` из `assets/networks/` в `filesDir/networks/`.

### `extractAvatars()` (private)
Перечисляет все файлы в `assets/avatars/` через `context.assets.list()` и копирует каждый.

### `createProfilesDir()` (private)
Создаёт `filesDir/profiles/` — директория для `experience.exp` (пишется Alexander в runtime).

### `primaryAbi() → String` (private)
Определяет первичный ABI устройства через `Build.SUPPORTED_ABIS[0]`.
Нормализует: `arm64-*` → `arm64-v8a`, `x86_64` → `x86_64`, остальное → `armeabi-v7a`.
Важно: APK содержит бинари для всех ABI, выбираем только нужный.

### `extractAsset(assetPath, dest)` (private)
`context.assets.open(path)` → `dest.outputStream()` → `copyTo()`.
При ошибке бросает `RuntimeException` — движок не может работать без бинаря.

## Константы

| Константа | Значение |
|-----------|---------|
| `CURRENT_VERSION` | `"1.0"` — менять при обновлении ассетов |
| `ALEXANDER_BINARY` | `"libalexander.so"` |
| `SHASHCHESS_BINARY` | `"libshashchess.so"` |
| `NNUE_FILE` | `"nn-37f18f62d772.nnue"` |
