package com.chessroyale.ui.sensei

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.chessroyale.databinding.FragmentTrainingBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

/**
 * TrainingFragment — тренировка позиций под руководством сенсея.
 * Студент ищет лучший ход Alexander в заданной позиции (до 3 попыток).
 */
@AndroidEntryPoint
class TrainingFragment : Fragment() {

    private var _binding: FragmentTrainingBinding? = null
    private val binding get() = _binding!!
    private val viewModel: TrainingViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentTrainingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.chessBoardView.onMoveSelected = { from, to ->
            viewModel.onStudentMove(from.name.lowercase() + to.name.lowercase())
        }

        binding.btnNextPosition.setOnClickListener { viewModel.loadNext() }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.trainingState.collect { state ->
                    binding.chessBoardView.setPosition(state.fen)
                    binding.tvTask.text     = state.taskDescription
                    binding.tvFeedback.text = state.feedback
                    binding.tvBestMove.text = state.bestMove.let { if (it.isNotEmpty()) "Best: $it" else "" }
                    binding.btnNextPosition.isEnabled = state.solved || state.attempts >= 3
                }
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
