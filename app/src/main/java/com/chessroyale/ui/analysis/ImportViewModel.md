# ImportViewModel.kt

ViewModel для импорта партии из PGN. Парсит ходы без сервера, используя `chesslib`.

## ImportState

| Поле | Описание |
|------|----------|
| `fen` | Позиция после последнего хода |
| `statusText` | Статус операции |
| `isProcessing` | Блокирует кнопку Import |
| `moveCount` | Число распознанных ходов |

## `importPgn(pgn)`

1. Убирает заголовки `[...]`, комментарии `{...}`, NAG `$N`, номера ходов.
2. Токенизирует → для каждого SAN-токена ищет ход через `board.legalMoves().firstOrNull { sanMove == token }`.
3. `board.doMove(move)` для каждого найденного хода.
4. `statusText = "Imported N moves"`.

Ошибки отдельных ходов игнорируются (пропуск токена).

## `reset()`
Сбрасывает `ImportState` в начальное значение.
