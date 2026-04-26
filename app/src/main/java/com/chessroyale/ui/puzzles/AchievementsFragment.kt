package com.chessroyale.ui.puzzles

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.chessroyale.databinding.FragmentAchievementsBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

/**
 * AchievementsFragment — достижения игрока.
 * Данные с FastAPI backend (GET /achievements/{userId}).
 * TODO: RecyclerView с адаптером AchievementAdapter.
 */
@AndroidEntryPoint
class AchievementsFragment : Fragment() {

    private var _binding: FragmentAchievementsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AchievementsViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentAchievementsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.achievementsState.collect { state ->
                    val text = if (state.achievements.isEmpty()) {
                        "No achievements yet"
                    } else {
                        state.achievements.joinToString("\n") {
                            "${if (it.unlocked) "✓" else "○"} ${it.title} — ${it.description}"
                        }
                    }
                    binding.tvAchievements.text = text
                }
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
