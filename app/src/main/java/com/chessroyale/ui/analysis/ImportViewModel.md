# ImportViewModel.kt

ViewModel for importing a game from PGN. Parses moves without server, using `chesslib`.

## ImportState

| Field | Description |
|------|----------|
| `fen` | Position after the last move |
| `statusText` | Operation status |
| `isProcessing` | Blocks the Import button |
| `moveCount` | Number of recognized moves |

## `importPgn(pgn)`

1. Removes headers `[...]`, comments `{...}`, NAG `$N`, move numbers.
2. Tokenizes → for each SAN token finds move via `board.legalMoves().firstOrNull { sanMove == token }`.
3. `board.doMove(move)` for each found move.
4. `statusText = "Imported N moves"`.

Errors of individual moves are ignored (skip token).

## `reset()`
Resets `ImportState` to initial value.
