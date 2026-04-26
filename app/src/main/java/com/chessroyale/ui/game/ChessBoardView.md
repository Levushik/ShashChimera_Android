# ChessBoardView.kt

Кастомная View шахматной доски. Canvas-рендеринг: клетки, Unicode фигуры, подсветка ходов, легальные ходы, flip.

## Class `ChessBoardView`

Extends `View`. Используется в `GameFragment`, `AnalysisFragment`, `ReviewFragment`, `TrainingFragment`, `GuidedGameFragment`.

---

### Публичный API

#### `setPosition(fen)`
Загружает позицию из FEN в `chesslib.Board`. Сбрасывает выбор и легальные ходы. `invalidate()`.

#### `setLastMove(from, to)`
Подсвечивает последний ход (жёлтый). Вызывается после каждого хода (своего и движка).

#### `flip(playAsBlack)`
Переворачивает доску. `flipped = true` → файлы a–h идут справа налево, ранги 1–8 сверху вниз.

#### `onMoveSelected: (from, to) -> Unit`
Callback при выборе хода пользователем. Fragment подписывается и передаёт ход в ViewModel.

#### `getBoard() → Board`
Возвращает текущее состояние доски (для ViewModel при анализе).

---

### Отрисовка

#### `drawSquares`
8×8 клеток: светлые `#F0D9B5`, тёмные `#B58863`. Стандартные шахматные цвета.

#### `drawHighlights`
1. Последний ход (жёлтый полупрозрачный) — `lastMoveFrom` + `lastMoveTo`
2. Выбранная клетка (красный) — `selectedSquare`

#### `drawPieces`
Unicode символы через `Paint.drawText`. Белые фигуры — `Color.WHITE`, чёрные — `#1A1D24` (почти чёрный, контрастен на светлых клетках). Тень `setShadowLayer` для глубины.

#### `drawLegalDots`
Маленькие круги на пустых целевых клетках, кольца вокруг клеток с вражескими фигурами.

---

### Touch handling

`onTouchEvent(ACTION_UP)`:
1. Первый тап → выбирает фигуру текущей стороны → вычисляет `legalTargets` через `board.legalMoves()`
2. Второй тап на легальную клетку → вызывает `onMoveSelected` callback
3. Второй тап на нелегальную → сброс выбора

---

### Координаты

`squareToFileRank(square)` → `(displayFile, displayRank)` с учётом `flipped`.
`touchToSquare(x, y)` → обратное преобразование пикселей → `Square`.
`boardOffset` — отступ для центрирования квадратной доски в прямоугольном View.
