# UCIParser.kt

Чистый парсер строк UCI-протокола. Без состояния — только статические методы.

## Object `UCIParser`

### Типы данных

#### `Score`
Sealed class: `Score.Cp(centipawns: Int)` или `Score.Mate(movesTo: Int)`.
- `Cp` — обычная оценка в сантипешках (100 = 1 пешка)
- `Mate` — мат в N ходов; отрицательное N = нас матуют

#### `InfoLine`
Структура результата парсинга `info`-строки.

| Поле | Тип | Описание |
|------|-----|---------|
| `depth` | `Int` | Глубина расчёта |
| `seldepth` | `Int?` | Selective depth |
| `score` | `Score` | Оценка позиции |
| `nodes` | `Long` | Рассчитанных узлов |
| `nps` | `Long?` | Узлов в секунду |
| `pv` | `List<String>` | Главная вариация (UCI-ходы) |
| `multipv` | `Int` | Номер линии (MultiPV режим) |
| `wdl` | `Triple?` | Win/Draw/Loss в промилле |

#### `BestMove`
`move: String` + `ponder: String?` — лучший ход и ход для обдумывания.

#### `UCIOption`
Описание UCI-опции движка (name, type, default, min, max, vars). Строится при handshake.

---

### `parseInfo(line) → InfoLine?`
Разбирает строку `info depth N score cp N pv ...`.
Токенизирует по пробелу, читает последовательно. `pv` — всё до конца строки.
Возвращает `null` если `depth == 0` или нет поля `score`.

### `parseBestMove(line) → BestMove?`
Разбирает `bestmove e2e4 ponder e7e5`.
Возвращает `null` если ход `(none)` (движок не нашёл ход — позиция мат/пат).

### `parseOption(line) → UCIOption?`
Разбирает `option name Hash type spin default 16 min 1 max 512`.
Используется при UCI handshake для построения UI настроек движка.

### Предикаты
- `isUciOk(line)` — строка == `"uciok"`
- `isReadyOk(line)` — строка == `"readyok"`
- `isBestMove(line)` — строка начинается с `"bestmove"`
- `isInfo(line)` — строка начинается с `"info"` и содержит `depth` и `score`
