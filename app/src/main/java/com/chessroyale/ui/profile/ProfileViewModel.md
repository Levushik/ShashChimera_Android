# ProfileViewModel.kt

ViewModel профиля игрока. Загружает статистику с FastAPI backend.

## ProfileState

| Поле | Описание |
|------|----------|
| `username` | Имя игрока |
| `rating` | Текущий рейтинг |
| `stats` | `GameStats(wins, draws, losses)` |
| `ratingHistory` | `List<Int>` — история рейтинга для LineChart |
| `gamesPlayed` | Общее число партий |
| `isLoading` | Флаг загрузки |

## Методы

### `loadProfile()`
TODO: `retrofit.getProfile(userId)`. Сейчас: демо-данные (rating=1450, W:23/D:7/L:15).

### `logout()`
TODO: очистить auth token, navigate to LoginFragment.
