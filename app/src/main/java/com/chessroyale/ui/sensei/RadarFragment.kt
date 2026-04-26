package com.chessroyale.ui.sensei

import android.graphics.Color
import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.chessroyale.databinding.FragmentRadarBinding
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

/**
 * RadarFragment — профиль студента (Spider / Radar chart, 6 параметров).
 * Использует MPAndroidChart RadarChart.
 */
@AndroidEntryPoint
class RadarFragment : Fragment() {

    private var _binding: FragmentRadarBinding? = null
    private val binding get() = _binding!!
    private val viewModel: RadarViewModel by viewModels()

    private val labels = listOf("Tactics", "Endgame", "Opening", "Positional", "Calculation", "Consistency")

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRadarBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        setupChart()

        binding.btnAnalyzeGame.setOnClickListener {
            // TODO: открыть диалог выбора PGN / передать из ProfileFragment
            viewModel.analyzeGame("")
        }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.radarState.collect { state ->
                    updateChart(state)
                    binding.tvGamesAnalyzed.text = "Games analyzed: ${state.gamesAnalyzed}"
                }
            }
        }
    }

    private fun setupChart() {
        binding.radarChart.apply {
            description.isEnabled = false
            webLineWidth        = 1f
            webColor            = Color.LTGRAY
            webLineWidthInner   = 1f
            webColorInner       = Color.LTGRAY
            webAlpha            = 100
            xAxis.valueFormatter = IndexAxisValueFormatter(labels)
            xAxis.textColor      = Color.WHITE
            yAxis.setDrawLabels(false)
            yAxis.axisMinimum    = 0f
            yAxis.axisMaximum    = 100f
            legend.isEnabled     = false
        }
    }

    private fun updateChart(state: RadarViewModel.RadarState) {
        val values = listOf(
            state.tactics, state.endgame, state.opening,
            state.positional, state.calculation, state.consistency
        ).map { RadarEntry(it) }

        val dataSet = RadarDataSet(values, "Student Profile").apply {
            color         = Color.parseColor("#FFD700")
            fillColor     = Color.parseColor("#FFD700")
            setDrawFilled(true)
            fillAlpha     = 80
            lineWidth     = 2f
            isDrawHighlightCircleEnabled = true
        }

        binding.radarChart.data = RadarData(dataSet)
        binding.radarChart.invalidate()
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
