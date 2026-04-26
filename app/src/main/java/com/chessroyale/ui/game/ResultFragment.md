# ResultFragment.kt

Экран итогов партии. Читает финальный `GameState` и предлагает «Новая партия» или «Разбор».

## Class `ResultFragment`

### `onViewCreated`
Читает `viewModel.gameState.value.result` (снапшот, не поток — партия уже закончена).
- `tvResult` — текст результата с Unicode королями
- `btnNewGame` → `action_result_to_setup` (popUpTo = GameSetup, inclusive)
- `btnReview` → `action_result_to_review` (ReviewFragment с той же позицией)
