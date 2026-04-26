# PuzzleRepository.kt

Получение задач и ежедневного задания через FastAPI backend.

## Методы

### `getDailyPuzzle(): Result<PuzzleDto>`
`GET /puzzles/daily`

### `getPuzzles(difficulty, count): Result<List<PuzzleDto>>`
`GET /puzzles?difficulty=N&count=N`
