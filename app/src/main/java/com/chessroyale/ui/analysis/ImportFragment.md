# ImportFragment.kt + ImportViewModel.kt

Importing a game in PGN format. Parses moves → displays the final position on the board.

## ImportState

| Field | Description |
|------|----------|
| `fen` | Position after the last move |
| `statusText` | "Paste PGN…" / "Imported N moves" / "Error: …" |
| `isProcessing` | Parsing flag |
| `moveCount` | Number of recognized moves |

## Fragment Binding

- `etPgn` — multiline EditText for PGN
- `btnImport` — start parsing; disabled when `isProcessing`
- `btnClear` — clear field + reset state
- `chessBoardView` — final position
- `tvStatus` — operation status

## ViewModel: `importPgn(pgn)`

1. Removes headers `[...]`, comments `{...}`, NAG `$N`, move numbers.
2. For each SAN token: `board.legalMoves().firstOrNull { sanMove == token }` → `board.doMove(move)`.
3. `fen = board.fen`, `moveCount = count`.

Uses `chesslib Board` + `sanMove()`. Parsing errors of individual moves are ignored (skip).
