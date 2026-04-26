# AndroidManifest.xml

Декларация компонентов и разрешений Android-приложения Chess Royale.

## Разрешения

| Разрешение | Зачем |
|-----------|-------|
| `INTERNET` | FastAPI backend (профили, паззлы, импорт PGN) + скачивание NNUE |
| `ACCESS_NETWORK_STATE` | Offline-first: проверяем сеть перед запросом к бэкенду |
| `FOREGROUND_SERVICE` | Фоновый анализ (EngineService) если пользователь включил опцию |
| `POST_NOTIFICATIONS` | Уведомление ForegroundService (Android 13+) |

## Компоненты

### `ChessRoyaleApp`
Application-класс. Точка инициализации Hilt DI и EngineBootstrapper.

### `MainActivity`
Единственная Activity. Хостит Navigation Component с 5 фрагментами (Play, Analysis, Sensei, Puzzles, Profile). `windowSoftInputMode=adjustResize` — клавиатура не перекрывает доску.

### `EngineService`
ForegroundService для фонового анализа. Запускается только если пользователь включил «Background Analysis» в настройках. `foregroundServiceType=dataSync` — категория для long-running вычислений без UI.

## android:hardwareAccelerated

`true` — ускоряет отрисовку `ChessBoardView` (Canvas) и анимации (confetti, MotionLayout).
