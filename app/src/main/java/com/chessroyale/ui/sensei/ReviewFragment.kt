package com.chessroyale.ui.sensei

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.chessroyale.databinding.FragmentReviewBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

/**
 * ReviewFragment — разбор партии ход за ходом.
 * Классифицирует каждый ход: excellent / good / acceptable / inaccuracy / mistake.
 * Портирует логику evaluate_student_move() из backend/engine/alexander_wrapper.py.
 */
@AndroidEntryPoint
class ReviewFragment : Fragment() {

    private var _binding: FragmentReviewBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ReviewViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentReviewBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.btnPrevMove.setOnClickListener { viewModel.prevMove() }
        binding.btnNextMove.setOnClickListener { viewModel.nextMove() }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.reviewState.collect { state ->
                    binding.chessBoardView.setPosition(state.fen)
                    binding.tvFeedback.text = state.feedback.uppercase()
                    binding.tvFeedback.setTextColor(feedbackColor(state.feedback))
                    binding.tvEvalLoss.text  = if (state.evalLoss >= 0) "-%.2f".format(state.evalLoss) else ""
                    binding.tvBestMove.text  = state.bestMove?.let { "Best: $it" } ?: ""
                    binding.tvMoveNum.text   = "${state.moveIndex + 1} / ${state.totalMoves}"
                }
            }
        }
    }

    private fun feedbackColor(feedback: String): Int {
        val ctx = requireContext()
        return when (feedback) {
            "excellent"   -> ctx.getColor(com.chessroyale.R.color.eval_excellent)
            "good"        -> ctx.getColor(com.chessroyale.R.color.eval_good)
            "acceptable"  -> ctx.getColor(com.chessroyale.R.color.eval_acceptable)
            "inaccuracy"  -> ctx.getColor(com.chessroyale.R.color.eval_inaccuracy)
            else          -> ctx.getColor(com.chessroyale.R.color.eval_mistake)
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
