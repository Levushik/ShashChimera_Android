package com.chessroyale.ui.analysis

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.chessroyale.databinding.FragmentCrossEvalBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

/**
 * CrossEvalFragment — сравнение оценки Alexander vs ShashChess на одной позиции.
 */
@AndroidEntryPoint
class CrossEvalFragment : Fragment() {

    private var _binding: FragmentCrossEvalBinding? = null
    private val binding get() = _binding!!
    private val viewModel: CrossEvalViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCrossEvalBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.btnCrossEval.setOnClickListener {
            val fen = binding.etFen.text.toString().trim()
                .ifEmpty { "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1" }
            viewModel.evaluate(fen)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.crossEvalState.collect { state ->
                    binding.tvAlexanderScore.text = "Alexander: ${state.alexanderScore}"
                    binding.tvShashScore.text     = "ShashChess: ${state.shashchessScore}"
                    binding.tvDiff.text           = "Δ: ${state.diff}"
                }
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
