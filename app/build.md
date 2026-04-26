# build.gradle (app)

Конфигурация Android-модуля Chess Royale.

## Ключевые параметры

| Параметр | Значение | Причина |
|----------|----------|---------|
| `minSdk` | 26 | Android 8.0+; ProcessBuilder с `redirectErrorStream` стабилен с API 26 |
| `targetSdk` | 34 | Android 14 |
| `abiFilters` | arm64-v8a, armeabi-v7a, x86_64 | arm64 — основной, armv7 — совместимость, x86_64 — эмулятор |
| `noCompress` | .so, .nnue, .avt, .bin | Запрещаем сжатие: файлы нужно читать через `assets.open()` без распаковки в temp |
| `BASE_URL` debug | `http://10.0.2.2:8000` | Стандартный localhost для Android-эмулятора |

## Зависимости

| Библиотека | Назначение |
|-----------|-----------|
| `kotlinx-coroutines-android` | Flow + async для UCI bridge |
| `navigation-fragment-ktx` | 5-tab bottom navigation |
| `room` | История партий (SQLite) |
| `hilt-android` | DI — инжектирует EngineManager в ViewModel |
| `retrofit2` + `gson` | HTTP к FastAPI backend |
| `MPAndroidChart` | Radar chart (профиль студента), рейтинг-график, donut |
| `chesslib` | Валидация ходов, FEN/PGN парсинг, генерация легальных ходов |
| `glide` | Загрузка аватаров пользователей |

## buildConfigField BASE_URL

В debug — `10.0.2.2:8000` (эмулятор видит localhost хост-машины через это IP).
В release — заменить на реальный сервер перед сборкой APK.
