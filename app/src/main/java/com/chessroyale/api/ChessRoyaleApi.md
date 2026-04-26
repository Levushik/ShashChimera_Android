# ChessRoyaleApi.kt

Retrofit интерфейс для FastAPI backend. Все suspend-функции.

## Endpoints

### Auth
| Method | Path | Request | Response |
|--------|------|---------|----------|
| POST | `auth/login` | `LoginRequest` | `AuthResponse` |
| POST | `auth/register` | `RegisterRequest` | `AuthResponse` |
| POST | `auth/refresh` | Bearer header | `AuthResponse` |

### Profile
| Method | Path | Описание |
|--------|------|---------|
| GET | `profile/{userId}` | Получить профиль |
| PUT | `profile/{userId}` | Обновить профиль |

### Games
| Method | Path | Параметры |
|--------|------|---------|
| GET | `games/{userId}` | `page`, `limit` (пагинация) |
| POST | `games/{userId}` | Сохранить партию |

### Puzzles
| Method | Path | Описание |
|--------|------|---------|
| GET | `puzzles/daily` | Задача дня |
| GET | `puzzles` | Список задач (`difficulty`, `count`) |

### Arenas
| Method | Path | Описание |
|--------|------|---------|
| GET | `arenas` | Список арен |
| GET | `arenas/{id}/leaderboard` | Таблица лидеров |

### Achievements
| Method | Path | Описание |
|--------|------|---------|
| GET | `achievements/{userId}` | Достижения игрока |
