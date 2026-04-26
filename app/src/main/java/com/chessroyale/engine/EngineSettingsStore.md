# EngineSettingsStore.kt

Singleton-хранилище UCI-опций для Alexander и ShashChess. Бэкенд — SharedPreferences.

## Class `EngineSettingsStore`

Hilt `@Singleton`, инжектируется в `EngineManager`.

### Формат ключей
`"{engineId}__{optionName}"` — например `"alexander__Hash"`, `"shashchess__Threads"`.

### Значения по умолчанию

| Движок | Опция | Дефолт |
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
Сохраняет значение UCI-опции. Вызывается из UI настроек и применяется к живому движку через `setoption`.

### `get(engineId, key) → String`
Читает значение. Если в SharedPreferences нет — возвращает дефолт из `defaults`. Никогда не возвращает `null`.

### `getAll(engineId) → Map<String, String>`
Возвращает все опции движка: дефолты перезаписываются сохранёнными значениями.
Используется в `EngineManager.startup()` для массовой отправки `setoption`.

### `reset(engineId)`
Удаляет все ключи движка из SharedPreferences → при следующем `getAll()` вернутся дефолты.

### `assetVersion: String`
Версия извлечённых ассетов (бинари, NNUE, аватары). `EngineBootstrapper` сравнивает с константой `CURRENT_VERSION` — если отличается, перезаписывает файлы.
