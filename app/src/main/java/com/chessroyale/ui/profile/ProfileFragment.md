# ProfileFragment.kt

Профиль игрока: имя, рейтинг, W/D/L (PieChart donut), история рейтинга (LineChart).

## Binding

`FragmentProfileBinding`:
- `tvUsername`, `tvRating`, `tvGames` — текстовые поля
- `pieChart` — MPAndroidChart `PieChart` (donut, W/D/L)
- `lineChart` — MPAndroidChart `LineChart` (история рейтинга)
- `btnLogout` → `viewModel.logout()`

## PieChart (donut)

`isDrawHoleEnabled=true`, `holeRadius=55f`.
Цвета: зелёный (W) / серый (D) / красный (L).
`setDrawEntryLabels(false)` — только цвета, без меток на срезах.

## LineChart

`mode = CUBIC_BEZIER`, `color=#FFD700`, `setDrawCircles(false)`.
Ось X = индекс партии, ось Y = рейтинг.
