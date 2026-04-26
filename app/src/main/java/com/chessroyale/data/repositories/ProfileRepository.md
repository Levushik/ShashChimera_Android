# ProfileRepository.kt

Загрузка и обновление профиля игрока через FastAPI backend.

## Методы

### `getProfile(userId): Result<ProfileDto>`
`GET /profile/{userId}` на `Dispatchers.IO`. `runCatching` оборачивает network-ошибки.

### `updateProfile(userId, dto): Result<ProfileDto>`
`PUT /profile/{userId}` с телом `ProfileDto`.
