# AchievementsViewModel.kt

ViewModel для достижений игрока. Загружает с FastAPI backend (TODO).

## AchievementsState

| Поле | Описание |
|------|----------|
| `achievements` | `List<Achievement>` — id, title, description, unlocked |
| `isLoading` | Флаг загрузки |

## `loadAchievements()`
TODO: `retrofit.getAchievements(userId)`. Сейчас: 5 демо-достижений (2 разблокированы).
