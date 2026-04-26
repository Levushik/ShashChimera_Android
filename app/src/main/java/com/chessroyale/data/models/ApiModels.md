# ApiModels.kt

Data-классы для сериализации/десериализации JSON (Gson). Соответствуют Pydantic-схемам FastAPI backend.

## Auth

| Класс | Поля |
|-------|------|
| `LoginRequest` | `username`, `password` |
| `RegisterRequest` | `username`, `email`, `password` |
| `AuthResponse` | `access_token`, `refresh_token`, `user_id`, `username` |

## Profile

`ProfileDto` — `user_id`, `username`, `rating`, `wins`, `draws`, `losses`, `rating_history`, `games_played`.

## Games

`GameDto` — `id`, `pgn`, `result`, `opponent`, `played_at`, `white_rating`, `black_rating`.

## Puzzles

`PuzzleDto` — `id`, `fen`, `solution` (UCI), `rating`, `title`.

## Arenas

`ArenaDto` — `id`, `name`, `time_control`, `participants`, `status`.
`LeaderboardEntryDto` — `rank`, `username`, `score`, `rating`.

## Achievements

`AchievementDto` — `id`, `title`, `description`, `unlocked`, `unlocked_at`.

## Gson annotations

`@SerializedName` используется для snake_case → camelCase маппинга.
