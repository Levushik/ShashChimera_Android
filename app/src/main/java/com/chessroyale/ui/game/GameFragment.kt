package com.chessroyale.ui.game

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.chessroyale.R
import com.chessroyale.databinding.FragmentGameBinding
import com.github.bhlangonijr.chesslib.Side
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

/**
 * GameFragment — экран активной партии.
 * ChessBoardView + статус-бар (ход, сложность) + индикатор думания движка.
 */
@AndroidEntryPoint
class GameFragment : Fragment() {

    private var _binding: FragmentGameBinding? = null
    private val binding get() = _binding!!
    private val viewModel: GameViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentGameBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        // Ход пользователя → передаём в ViewModel
        binding.chessBoardView.onMoveSelected = { from, to ->
            viewModel.onPlayerMove(from, to)
        }

        binding.btnFlip.setOnClickListener   { viewModel.flipBoard() }
        binding.btnResign.setOnClickListener { viewModel.resign() }

        // Наблюдаем за GameState
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.gameState.collect { state ->
                    // Обновляем доску
                    binding.chessBoardView.setPosition(state.fen)
                    binding.chessBoardView.setLastMove(state.lastMoveFrom, state.lastMoveTo)
                    binding.chessBoardView.flip(state.playerSide == Side.BLACK)

                    // Индикатор думания
                    binding.progressEngine.visibility =
                        if (state.engineThinking) View.VISIBLE else View.GONE

                    // Статус-текст
                    binding.tvStatus.text = when {
                        state.gameOver -> when (state.result) {
                            GameViewModel.GameResult.WHITE_WINS -> "White wins!"
                            GameViewModel.GameResult.BLACK_WINS -> "Black wins!"
                            GameViewModel.GameResult.DRAW       -> "Draw!"
                            null -> ""
                        }
                        state.isPlayerTurn  -> "Your move"
                        state.engineThinking -> "Engine thinking…"
                        else -> ""
                    }

                    // Партия окончена → переход к ResultFragment (only once)
                    if (state.gameOver) {
                        val nav = findNavController()
                        if (nav.currentDestination?.id == R.id.gameFragment) {
                            nav.navigate(R.id.action_game_to_result)
                        }
                    }
                }
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
