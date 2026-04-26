# ImportFragment.kt + ImportViewModel.kt

Импорт партии в формате PGN. Парсит ходы → отображает финальную позицию на доске.

## ImportState

| Поле | Описание |
|------|----------|
| `fen` | Позиция после последнего хода |
| `statusText` | "Paste PGN…" / "Imported N moves" / "Error: …" |
| `isProcessing` | Флаг парсинга |
| `moveCount` | Число распознанных ходов |

## Fragment Binding

- `etPgn` — многострочный EditText для PGN
- `btnImport` — запуск парсинга; disabled при `isProcessing`
- `btnClear` — очистить поле + сброс состояния
- `chessBoardView` — итоговая позиция
- `tvStatus` — статус операции

## ViewModel: `importPgn(pgn)`

1. Убирает заголовки `[...]`, комментарии `{...}`, NAG `$N`, номера ходов.
2. Для каждого SAN-токена: `board.legalMoves().firstOrNull { sanMove == token }` → `board.doMove(move)`.
3. `fen = board.fen`, `moveCount = count`.

Использует `chesslib Board` + `sanMove()`. Ошибки парсинга отдельных ходов игнорируются (пропуск).
