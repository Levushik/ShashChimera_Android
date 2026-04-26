package com.chessroyale.ui.puzzles

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.chessroyale.databinding.FragmentDailyChallengeBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

/**
 * DailyChallengeFragment — ежедневное задание (tactical puzzle).
 * Получает задачу дня с FastAPI backend (GET /puzzles/daily).
 */
@AndroidEntryPoint
class DailyChallengeFragment : Fragment() {

    private var _binding: FragmentDailyChallengeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: DailyChallengeViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDailyChallengeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.chessBoardView.onMoveSelected = { from, to ->
            viewModel.onMove(from.name.lowercase() + to.name.lowercase())
        }

        binding.btnHint.setOnClickListener { viewModel.requestHint() }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.challengeState.collect { state ->
                    binding.chessBoardView.setPosition(state.fen)
                    binding.tvTitle.text    = state.title
                    binding.tvFeedback.text = state.feedback
                    binding.tvHint.text     = state.hint
                    binding.btnHint.isEnabled = !state.solved
                }
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
