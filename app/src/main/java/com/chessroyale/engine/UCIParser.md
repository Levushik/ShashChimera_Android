# UCIParser.kt

Pure parser for UCI protocol strings. Stateless — only static methods.

## Object `UCIParser`

### Data types

#### `Score`
Sealed class: `Score.Cp(centipawns: Int)` or `Score.Mate(movesTo: Int)`.
- `Cp` — regular evaluation in centipawns (100 = 1 pawn)
- `Mate` — mate in N moves; negative N = we are mated

#### `InfoLine`
Structure of parsing result of `info` line.

| Field | Type | Description |
|------|-----|---------|
| `depth` | `Int` | Calculation depth |
| `seldepth` | `Int?` | Selective depth |
| `score` | `Score` | Position evaluation |
| `nodes` | `Long` | Calculated nodes |
| `nps` | `Long?` | Nodes per second |
| `pv` | `List<String>` | Main variation (UCI moves) |
| `multipv` | `Int` | Line number (MultiPV mode) |
| `wdl` | `Triple?` | Win/Draw/Loss in permille |

#### `BestMove`
`move: String` + `ponder: String?` — best move and ponder move.

#### `UCIOption`
Description of UCI option of engine (name, type, default, min, max, vars). Built during handshake.

---

### `parseInfo(line) → InfoLine?`
Parses line `info depth N score cp N pv ...`.
Tokenizes by space, reads sequentially. `pv` — everything to end of line.
Returns `null` if `depth == 0` or no `score` field.

### `parseBestMove(line) → BestMove?`
Parses `bestmove e2e4 ponder e7e5`.
Returns `null` if move `(none)` (engine didn't find move — position is mate/stalemate).

### `parseOption(line) → UCIOption?`
Parses `option name Hash type spin default 16 min 1 max 512`.
Used during UCI handshake to build engine settings UI.

### Predicates
- `isUciOk(line)` — line == `"uciok"`
- `isReadyOk(line)` — line == `"readyok"`
- `isBestMove(line)` — line starts with `"bestmove"`
- `isInfo(line)` — line starts with `"info"` and contains `depth` and `score`
