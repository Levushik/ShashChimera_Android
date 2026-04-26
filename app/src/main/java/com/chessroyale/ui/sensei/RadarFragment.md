# RadarFragment.kt

Профиль студента — Spider/Radar chart по 6 осям. Использует `MPAndroidChart RadarChart`.

## Binding

`FragmentRadarBinding`:
- `radarChart` — `RadarChart` из MPAndroidChart
- `tvGamesAnalyzed` — число проанализированных партий
- `btnAnalyzeGame` — запуск анализа новой партии (PGN)

## Chart

`setupChart()`:
- `webColor` / `webColorInner` = `Color.LTGRAY`
- `xAxis.valueFormatter` = `IndexAxisValueFormatter(labels)` → метки осей на русском/английском
- `yAxis.axisMaximum = 100f` — шкала 0–100

`updateChart(state)`:
- Создаёт `RadarEntry` для каждого параметра.
- `RadarDataSet`: gold (#FFD700), `setDrawFilled(true)`, `fillAlpha=80`.

## Labels

```
["Tactics", "Endgame", "Opening", "Positional", "Calculation", "Consistency"]
```

## Flow: `radarState`

`updateChart(state)` + `tvGamesAnalyzed.text`.
