# SenseiHomeFragment.kt

Главный экран таба Sensei. Меню из 5 кнопок навигации.

## Кнопки → Actions

| Кнопка | Action ID | Назначение |
|--------|-----------|-----------|
| `btnReview` | `action_sensei_to_review` | Разбор партии |
| `btnTraining` | `action_sensei_to_training` | Тренировка позиций |
| `btnOpening` | `action_sensei_to_opening` | Дебютный тренажёр |
| `btnGuided` | `action_sensei_to_guided` | Партия с наставником |
| `btnRadar` | `action_sensei_to_radar` | Профиль студента (Radar) |

## ViewModel

Отсутствует — только навигация через `findNavController().navigate(actionId)`.
