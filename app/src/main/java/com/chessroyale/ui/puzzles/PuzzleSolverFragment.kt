package com.chessroyale.ui.puzzles

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.chessroyale.databinding.FragmentPuzzleSolverBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

/**
 * PuzzleSolverFragment — решение тактических задач.
 * Загружает задачи с FastAPI backend (GET /puzzles?difficulty=N).
 */
@AndroidEntryPoint
class PuzzleSolverFragment : Fragment() {

    private var _binding: FragmentPuzzleSolverBinding? = null
    private val binding get() = _binding!!
    private val viewModel: PuzzleSolverViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentPuzzleSolverBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.chessBoardView.onMoveSelected = { from, to ->
            viewModel.onMove(from.name.lowercase() + to.name.lowercase())
        }

        binding.btnNext.setOnClickListener   { viewModel.loadNext() }
        binding.btnSkip.setOnClickListener   { viewModel.skip() }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.puzzleState.collect { state ->
                    binding.chessBoardView.setPosition(state.fen)
                    binding.tvPuzzleNum.text = "#${state.puzzleIndex + 1}"
                    binding.tvRating.text    = "Rating: ${state.rating}"
                    binding.tvFeedback.text  = state.feedback
                    binding.btnNext.isEnabled = state.solved || state.skipped
                }
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
