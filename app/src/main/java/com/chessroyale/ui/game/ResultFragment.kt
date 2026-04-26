package com.chessroyale.ui.game

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.chessroyale.R
import com.chessroyale.databinding.FragmentResultBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * ResultFragment — экран результата партии.
 * Показывает W/D/L, кнопки «Новая партия» и «Разбор».
 */
@AndroidEntryPoint
class ResultFragment : Fragment() {

    private var _binding: FragmentResultBinding? = null
    private val binding get() = _binding!!
    private val viewModel: GameViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentResultBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val state = viewModel.gameState.value

        binding.tvResult.text = when (state.result) {
            GameViewModel.GameResult.WHITE_WINS -> "White wins! ♔"
            GameViewModel.GameResult.BLACK_WINS -> "Black wins! ♚"
            GameViewModel.GameResult.DRAW       -> "Draw! ½–½"
            null -> ""
        }

        binding.btnNewGame.setOnClickListener {
            findNavController().navigate(R.id.action_result_to_setup)
        }
        binding.btnReview.setOnClickListener {
            findNavController().navigate(R.id.action_result_to_review)
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
