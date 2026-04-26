package com.chessroyale.ui.profile

import android.graphics.Color
import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.chessroyale.databinding.FragmentProfileBinding
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

/**
 * ProfileFragment — профиль игрока.
 * W/D/L PieChart (donut), рейтинговый LineChart, имя и рейтинг.
 * Использует MPAndroidChart.
 */
@AndroidEntryPoint
class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ProfileViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        setupPieChart()
        setupLineChart()

        binding.btnLogout.setOnClickListener { viewModel.logout() }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.profileState.collect { state ->
                    binding.tvUsername.text = state.username
                    binding.tvRating.text   = "Rating: ${state.rating}"
                    binding.tvGames.text    = "Games: ${state.gamesPlayed}"
                    updatePieChart(state.stats)
                    updateLineChart(state.ratingHistory)
                }
            }
        }
    }

    private fun setupPieChart() {
        binding.pieChart.apply {
            description.isEnabled = false
            isDrawHoleEnabled      = true
            holeRadius             = 55f
            transparentCircleRadius = 60f
            setHoleColor(Color.TRANSPARENT)
            legend.isEnabled       = false
            setDrawEntryLabels(false)
        }
    }

    private fun updatePieChart(stats: ProfileViewModel.GameStats) {
        val entries = listOf(
            PieEntry(stats.wins.toFloat(),   "W"),
            PieEntry(stats.draws.toFloat(),  "D"),
            PieEntry(stats.losses.toFloat(), "L")
        )
        val dataSet = PieDataSet(entries, "").apply {
            colors = listOf(
                Color.parseColor("#4CAF50"),   // wins — green
                Color.parseColor("#9E9E9E"),   // draws — grey
                Color.parseColor("#F44336")    // losses — red
            )
            sliceSpace   = 2f
            selectionShift = 5f
        }
        binding.pieChart.data = PieData(dataSet)
        binding.pieChart.invalidate()
    }

    private fun setupLineChart() {
        binding.lineChart.apply {
            description.isEnabled = false
            setTouchEnabled(false)
            axisRight.isEnabled   = false
            xAxis.setDrawGridLines(false)
            axisLeft.textColor    = Color.WHITE
            xAxis.textColor       = Color.WHITE
            legend.isEnabled      = false
        }
    }

    private fun updateLineChart(history: List<Int>) {
        if (history.isEmpty()) return
        val entries = history.mapIndexed { i, v -> Entry(i.toFloat(), v.toFloat()) }
        val dataSet = LineDataSet(entries, "Rating").apply {
            color       = Color.parseColor("#FFD700")
            valueTextColor = Color.WHITE
            lineWidth   = 2f
            setDrawCircles(false)
            mode        = LineDataSet.Mode.CUBIC_BEZIER
        }
        binding.lineChart.data = LineData(dataSet)
        binding.lineChart.invalidate()
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
