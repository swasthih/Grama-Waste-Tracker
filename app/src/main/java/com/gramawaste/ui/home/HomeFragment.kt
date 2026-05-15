package com.gramawaste.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.gramawaste.R
import com.gramawaste.databinding.FragmentHomeBinding
import java.text.SimpleDateFormat
import java.util.*

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // ✅ Dynamic date
        val sdf = SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault())
        binding.tvDate.text = sdf.format(Date())

        observeViewModel()
    }

    private fun observeViewModel() {

        // 🚛 Tractor status
        viewModel.tractorLocation.observe(viewLifecycleOwner) { location ->

            if (location == null || !location.isActive) {

                binding.cardTractorStatus.setCardBackgroundColor(
                    requireContext().getColor(android.R.color.holo_red_light)
                )

                binding.tvTractorStatus.text =
                    getString(R.string.tractor_not_active)

                binding.tvEta.text = "--"

            } else {

                binding.cardTractorStatus.setCardBackgroundColor(
                    requireContext().getColor(android.R.color.holo_green_dark)
                )

                binding.tvTractorStatus.text =
                    getString(R.string.tractor_active)
            }
        }

        // ⏱ ETA updates
        viewModel.estimatedEta.observe(viewLifecycleOwner) { eta ->
            binding.tvEta.text = eta ?: "--"
        }

        // 📍 Blackspot count
        viewModel.pendingBlackspots.observe(viewLifecycleOwner) { count ->
            binding.tvBlackspotCount.text = count.toString()
        }

        // 📅 ✅ FIXED: Schedule from Firebase
        viewModel.schedule.observe(viewLifecycleOwner) { schedule ->
            binding.tvSchedule.text = schedule
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}