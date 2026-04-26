# Repositories

Слой данных между ViewModels и API. Все методы возвращают `Result<T>` — ошибки сети не крашат UI.

## ProfileRepository

| Метод | Endpoint | Возвращает |
|-------|---------|-----------|
| `getProfile(userId)` | GET `/profile/{userId}` | `Result<ProfileDto>` |
| `updateProfile(userId, dto)` | PUT `/profile/{userId}` | `Result<ProfileDto>` |

## PuzzleRepository

| Метод | Endpoint | Возвращает |
|-------|---------|-----------|
| `getDailyPuzzle()` | GET `/puzzles/daily` | `Result<PuzzleDto>` |
| `getPuzzles(difficulty, count)` | GET `/puzzles` | `Result<List<PuzzleDto>>` |

## GameRepository

| Метод | Endpoint | Возвращает |
|-------|---------|-----------|
| `getGames(userId, page)` | GET `/games/{userId}` | `Result<List<GameDto>>` |
| `saveGame(userId, pgn, result, opponent)` | POST `/games/{userId}` | `Result<GameDto>` |

## Паттерн

```kotlin
// В ViewModel:
viewModelScope.launch {
    repo.getProfile(userId)
        .onSuccess { _state.update { s -> s.copy(profile = it) } }
        .onFailure { _state.update { s -> s.copy(error = it.message) } }
}
```

## Threading

`withContext(Dispatchers.IO)` внутри каждого метода — вызывать можно из любого контекста.
