# ArenasViewModel.kt

ViewModel для списка арен. Загружает с FastAPI backend (TODO).

## ArenasState

| Поле | Описание |
|------|----------|
| `arenas` | `List<Arena>` — id, name, timeControl, participants |
| `isLoading` | Флаг загрузки |
| `error` | Ошибка сети |

## `loadArenas()`
TODO: `retrofit.getArenas()`. Сейчас: 4 демо-арены (Bullet/Blitz/Rapid/Classical).
