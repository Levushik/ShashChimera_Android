package com.chessroyale.ui.analysis

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.chessroyale.databinding.FragmentImportBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

/**
 * ImportFragment — импорт партии в формате PGN.
 * Вставить PGN → отправить в ReviewFragment или сохранить на сервер.
 */
@AndroidEntryPoint
class ImportFragment : Fragment() {

    private var _binding: FragmentImportBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ImportViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentImportBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.btnImport.setOnClickListener {
            val pgn = binding.etPgn.text.toString().trim()
            if (pgn.isNotEmpty()) viewModel.importPgn(pgn)
        }

        binding.btnClear.setOnClickListener {
            binding.etPgn.text?.clear()
            viewModel.reset()
        }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.importState.collect { state ->
                    binding.tvStatus.text = state.statusText
                    binding.chessBoardView.setPosition(state.fen)
                    binding.btnImport.isEnabled = !state.isProcessing
                }
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
