package com.chessroyale.ui.puzzles

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.chessroyale.R
import com.chessroyale.databinding.FragmentPuzzleHomeBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * PuzzleHomeFragment — главный экран таба Puzzles/Arena.
 * Меню: Daily Challenge / Puzzle Solver / Arenas / Achievements.
 */
@AndroidEntryPoint
class PuzzleHomeFragment : Fragment() {

    private var _binding: FragmentPuzzleHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentPuzzleHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.btnDailyChallenge.setOnClickListener { findNavController().navigate(R.id.action_puzzles_to_daily) }
        binding.btnPuzzleSolver.setOnClickListener   { findNavController().navigate(R.id.action_puzzles_to_solver) }
        binding.btnArenas.setOnClickListener         { findNavController().navigate(R.id.action_puzzles_to_arenas) }
        binding.btnAchievements.setOnClickListener   { findNavController().navigate(R.id.action_puzzles_to_achievements) }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
