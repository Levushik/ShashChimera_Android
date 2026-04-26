package com.chessroyale.ui.analysis

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.chessroyale.databinding.FragmentOracleBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

/**
 * OracleFragment — кросс-анализ позиции двумя движками одновременно
 * с объяснением расхождения оценок.
 * Alexander (сенсей) + ShashChess (сильный анализ) → сравнение оценок.
 */
@AndroidEntryPoint
class OracleFragment : Fragment() {

    private var _binding: FragmentOracleBinding? = null
    private val binding get() = _binding!!
    private val viewModel: OracleViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentOracleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.chessBoardView.onMoveSelected = { from, to ->
            viewModel.onMove(from.name.lowercase() + to.name.lowercase())
        }

        binding.btnAsk.setOnClickListener {
            val fen = binding.etFen.text.toString().trim()
            if (fen.isNotEmpty()) viewModel.consult(fen)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.oracleState.collect { state ->
                    binding.chessBoardView.setPosition(state.fen)
                    binding.tvAlexScore.text  = state.alexanderScore
                    binding.tvShashScore.text = state.shashChessScore
                    binding.tvVerdict.text    = state.verdict
                    binding.tvBestMove.text   = state.bestMove?.let { "Best: $it" } ?: ""
                    binding.progressOracle.visibility =
                        if (state.isAnalyzing) View.VISIBLE else View.GONE
                }
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
