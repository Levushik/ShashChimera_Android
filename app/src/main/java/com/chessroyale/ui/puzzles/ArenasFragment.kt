package com.chessroyale.ui.puzzles

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.chessroyale.databinding.FragmentArenasBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

/**
 * ArenasFragment — список арен (Bullet / Blitz / Rapid / Classical).
 * Данные с FastAPI backend (GET /arenas).
 * TODO: подключить RecyclerView с адаптером ArenaAdapter.
 */
@AndroidEntryPoint
class ArenasFragment : Fragment() {

    private var _binding: FragmentArenasBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ArenasViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentArenasBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.arenasState.collect { state ->
                    binding.tvArenasPlaceholder.text = when {
                        state.isLoading -> "Loading arenas..."
                        state.arenas.isEmpty() -> "No arenas available"
                        else -> state.arenas.joinToString("\n") { "${it.name} — ${it.timeControl}" }
                    }
                }
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
