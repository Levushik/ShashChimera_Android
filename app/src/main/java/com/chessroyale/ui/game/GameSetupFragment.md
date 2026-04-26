# GameSetupFragment.kt

Экран выбора цвета и сложности перед партией.

## Class `GameSetupFragment`

Shared ViewModel `GameViewModel` через `activityViewModels()` — чтобы `GameFragment` видел тот же стейт.

### `onViewCreated`
`btnStartGame` → читает выбор из `RadioGroup` (цвет + сложность) → вызывает `viewModel.startGame()` → навигация к `GameFragment`.

Случайный цвет: `Math.random() > 0.5`.
