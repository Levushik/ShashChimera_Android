# ArenasFragment.kt + ArenasViewModel.kt

Список активных арен (Bullet / Blitz / Rapid / Classical). Данные с FastAPI backend.

## ArenasState

| Поле | Описание |
|------|----------|
| `arenas` | `List<Arena>` — id, name, timeControl, participants |
| `isLoading` | Флаг загрузки |
| `error` | Ошибка сети |

## Fragment

Пока `tvArenasPlaceholder` — текстовый список арен.
TODO: `RecyclerView` + `ArenaAdapter`.

## ViewModel

### `loadArenas()`
TODO: `retrofit.getArenas()`. Сейчас: демо-список (4 арены).
