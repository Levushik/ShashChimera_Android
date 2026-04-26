package com.chessroyale.ui.sensei

import android.os.Bundle
import android.view.*
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.chessroyale.databinding.FragmentOpeningTrainerBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

/**
 * OpeningTrainerFragment — тренировка 6 дебютов.
 * Студент воспроизводит теоретическую последовательность, Alexander проверяет соответствие.
 */
@AndroidEntryPoint
class OpeningTrainerFragment : Fragment() {

    private var _binding: FragmentOpeningTrainerBinding? = null
    private val binding get() = _binding!!
    private val viewModel: OpeningTrainerViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentOpeningTrainerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        // Spinner с 6 дебютами
        val names = viewModel.getOpeningNames()
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, names)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerOpening.adapter = adapter
        binding.spinnerOpening.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, v: View?, pos: Int, id: Long) {
                viewModel.selectOpening(pos)
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        binding.chessBoardView.onMoveSelected = { from, to ->
            viewModel.onStudentMove(from.name.lowercase() + to.name.lowercase())
        }

        binding.btnReset.setOnClickListener { viewModel.reset() }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.openingState.collect { state ->
                    binding.chessBoardView.setPosition(state.fen)
                    binding.tvProgress.text  = "${state.progress} / ${state.total}"
                    binding.tvFeedback.text  = state.feedback
                    if (state.completed) {
                        binding.tvFeedback.setTextColor(requireContext().getColor(com.chessroyale.R.color.eval_excellent))
                    }
                }
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
