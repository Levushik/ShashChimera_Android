# MainActivity.kt

Единственная Activity приложения. Хостит Navigation Component с 5 табами (bottom navigation).

## Class `MainActivity`

`@AndroidEntryPoint` — Hilt инжектирует `DualEngineController`.

---

### `setupNavigation()`
Находит `NavHostFragment` по ID `nav_host_fragment`, привязывает к `BottomNavigationView` через `setupWithNavController()`. Смена таба = навигация к root-фрагменту таба.

### `observeEngineState()`
Подписывается на `StateFlow<EngineManager.State>` обоих движков.
При `State.Error` → показывает `Snackbar` с описанием ошибки.
Используется `repeatOnLifecycle(STARTED)` — автоматически останавливает подписку когда Activity в фоне.

### `onPause()`
Если фоновый анализ выключен → `dualEngine.pause()` (stop расчёта).
Если включён → `startForegroundService(EngineService)` для удержания процесса.

### `onResume()`
`dualEngine.resume()` — перезапускает движки если они были остановлены.
`stopService(EngineService)` — если вернулись из фона, Service больше не нужен.

### `onDestroy()`
`dualEngine.destroy()` → полный shutdown обоих движков.

---

## Layout

`activity_main.xml` содержит:
- `FragmentContainerView` (id: `nav_host_fragment`) — хост Navigation
- `BottomNavigationView` (id: `bottom_nav`) — 5 табов из `bottom_nav_menu.xml`
