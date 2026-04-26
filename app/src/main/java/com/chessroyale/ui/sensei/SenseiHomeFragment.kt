package com.chessroyale.ui.sensei

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.chessroyale.R
import com.chessroyale.databinding.FragmentSenseiHomeBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * SenseiHomeFragment — главный экран таба Sensei.
 * Меню: Review / Training / Opening Trainer / Guided Game / Student Radar.
 */
@AndroidEntryPoint
class SenseiHomeFragment : Fragment() {

    private var _binding: FragmentSenseiHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentSenseiHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.btnReview.setOnClickListener   { findNavController().navigate(R.id.action_sensei_to_review) }
        binding.btnTraining.setOnClickListener { findNavController().navigate(R.id.action_sensei_to_training) }
        binding.btnOpening.setOnClickListener  { findNavController().navigate(R.id.action_sensei_to_opening) }
        binding.btnGuided.setOnClickListener   { findNavController().navigate(R.id.action_sensei_to_guided) }
        binding.btnRadar.setOnClickListener    { findNavController().navigate(R.id.action_sensei_to_radar) }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
