package com.chessroyale.ui.sensei

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.chessroyale.databinding.FragmentGuidedGameBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

/**
 * GuidedGameFragment — партия под руководством сенсея.
 * После каждого хода студента Alexander оценивает ход и даёт подсказку.
 * Портирует guided_move() + generate_hint() из alexander_wrapper.py.
 */
@AndroidEntryPoint
class GuidedGameFragment : Fragment() {

    private var _binding: FragmentGuidedGameBinding? = null
    private val binding get() = _binding!!
    private val viewModel: GuidedGameViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentGuidedGameBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.chessBoardView.onMoveSelected = { from, to ->
            viewModel.onStudentMove(from.name.lowercase() + to.name.lowercase())
        }

        binding.btnHint.setOnClickListener { viewModel.requestHint() }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.guidedState.collect { state ->
                    binding.chessBoardView.setPosition(state.fen)
                    binding.tvHint.text     = state.hintText
                    binding.tvFeedback.text = state.feedback
                    binding.tvScore.text    = state.scoreText
                }
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
