package com.chessroyale.ui.analysis

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.chessroyale.R
import com.chessroyale.databinding.FragmentAnalysisBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

/**
 * AnalysisFragment — анализ позиции: глубина, оценка, PV.
 * Пользователь вводит FEN или устанавливает позицию на доске.
 */
@AndroidEntryPoint
class AnalysisFragment : Fragment() {

    private var _binding: FragmentAnalysisBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AnalysisViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAnalysisBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        // Запуск анализа
        binding.btnAnalyze.setOnClickListener {
            val fen = binding.etFen.text.toString().trim()
                .ifEmpty { "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1" }
            viewModel.analyze(fen)
            binding.chessBoardView.setPosition(fen)
        }

        // Ход на доске → обновляем FEN в поле
        binding.chessBoardView.onMoveSelected = { from, to ->
            viewModel.onBoardMove(from, to)
            binding.etFen.setText(viewModel.currentFen)
        }

        // Наблюдаем результаты анализа
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.analysisState.collect { state ->
                    binding.tvDepth.text   = "Depth: ${state.depth}"
                    binding.tvScore.text   = "Score: ${state.scoreText}"
                    binding.tvBestMove.text = "Best: ${state.bestMove ?: "–"}"
                    binding.tvPv.text      = state.pvText
                }
            }
        }

        binding.btnStop.setOnClickListener { viewModel.stop() }
        binding.btnImport.setOnClickListener { findNavController().navigate(R.id.action_analysis_to_import) }
        binding.btnOracle.setOnClickListener { findNavController().navigate(R.id.action_analysis_to_oracle) }
        binding.btnCrossEval.setOnClickListener { findNavController().navigate(R.id.action_analysis_to_crosseval) }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
