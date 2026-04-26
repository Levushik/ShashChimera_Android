# GameRepository.kt

Сохранение и загрузка истории партий через FastAPI backend.

## Методы

### `getGames(userId, page): Result<List<GameDto>>`
`GET /games/{userId}?page=N&limit=20`

### `saveGame(userId, pgn, result, opponent): Result<GameDto>`
`POST /games/{userId}` с телом `GameDto(pgn, result, opponent)`.
