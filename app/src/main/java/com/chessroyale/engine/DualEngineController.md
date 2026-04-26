# DualEngineController.kt

Singleton-оркестратор двух движков: Alexander (сенсей) и ShashChess (анализ). Единственная точка доступа к движкам из всего приложения.

## Class `DualEngineController`

Hilt `@Singleton`. Инжектируется в ViewModel'ы и EngineService.

---

### Поля

| Поле | Тип | Описание |
|------|-----|---------|
| `alexander` | `EngineManager` | Движок-сенсей для обучения и сенсей-режима |
| `shashchess` | `EngineManager` | Движок анализа позиций |
| `senseiBridge` | `UCIBridge(alexander)` | API уровня задач для сенсей-функций |
| `analysisBridge` | `UCIBridge(shashchess)` | API уровня задач для анализа |

---

### `initialize()`
Вызывается из `ChessRoyaleApp.onCreate()` на `Dispatchers.IO`.
1. `bootstrapper.setup()` — синхронно извлекает бинари/ассеты (пропускает если версия актуальна)
2. Запускает `alexander.startup()` и `shashchess.startup()` **параллельно** (два `launch`)

### `pause()`
Отправляет `stop` обоим движкам — прерывает расчёт. Вызывается из `onPause()` когда фоновый режим выключен. Процессы остаются живыми.

### `resume()`
Перезапускает движки если они в состоянии `Stopped` или `Idle`. Вызывается из `onResume()`.

### `destroy()`
Полный `shutdown()` обоих движков. Вызывается из `onDestroy()`.

---

## Разделение ответственности

| Экран | Движок | Bridge |
|-------|--------|--------|
| Game (противник) | ShashChess | `analysisBridge.getMove()` |
| Analysis | ShashChess | `analysisBridge.analyze()` |
| Cross-eval | Оба | оба bridge |
| Sensei / Review | Alexander | `senseiBridge.getSenseiMove()` |
| Training hints | Alexander | `senseiBridge.analyze()` |
| Opening trainer | Alexander | `senseiBridge.getSenseiMove()` |
