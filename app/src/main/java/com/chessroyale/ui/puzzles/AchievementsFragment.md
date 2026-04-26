# AchievementsFragment.kt + AchievementsViewModel.kt

Достижения игрока. Список с иконками ✓/○ (разблокировано/нет).

## Achievement

`id`, `title`, `description`, `unlocked: Boolean`.

## Fragment

`tvAchievements` — текстовый список (TODO: RecyclerView + AchievementAdapter с иконками).
Формат: `"✓ First Win — Win your first game"`.

## ViewModel

### `loadAchievements()`
TODO: `retrofit.getAchievements(userId)`. Сейчас: 5 демо-достижений (2 разблокированы).
