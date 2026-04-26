package com.chessroyale.ui.game

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.chessroyale.R
import com.chessroyale.databinding.FragmentGameSetupBinding
import com.github.bhlangonijr.chesslib.Side
import dagger.hilt.android.AndroidEntryPoint

/**
 * GameSetupFragment — экран настройки новой партии.
 * Выбор цвета (белые / чёрные / случайно) и уровня сложности.
 */
@AndroidEntryPoint
class GameSetupFragment : Fragment() {

    private var _binding: FragmentGameSetupBinding? = null
    private val binding get() = _binding!!
    private val viewModel: GameViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentGameSetupBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.btnStartGame.setOnClickListener {
            val side = when (binding.rgColor.checkedRadioButtonId) {
                R.id.rbBlack  -> Side.BLACK
                R.id.rbRandom -> if (Math.random() > 0.5) Side.WHITE else Side.BLACK
                else          -> Side.WHITE
            }
            val difficulty = when (binding.rgDifficulty.checkedRadioButtonId) {
                R.id.rbBeginner -> "beginner"
                R.id.rbEasy     -> "easy"
                R.id.rbHard     -> "hard"
                R.id.rbExpert   -> "expert"
                else            -> "medium"
            }
            viewModel.startGame(side, difficulty)
            findNavController().navigate(R.id.action_setup_to_game)
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
