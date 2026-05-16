package com.jenugumpu.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.jenugumpu.HoneyGrader
import com.jenugumpu.databinding.FragmentHomeBinding
import com.jenugumpu.viewmodel.CollectiveViewModel
import java.text.SimpleDateFormat
import java.util.*

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: CollectiveViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // ── Collective Stock ──────────────────────────────────────────────────
        viewModel.totalCollectiveStock.observe(viewLifecycleOwner) { total ->
            binding.tvTotalStock.text = "%.1f kg".format(total)
        }

        viewModel.memberCount.observe(viewLifecycleOwner) { count ->
            binding.tvMemberCount.text = count.toString()
        }

        // ── Price Monitor (static sample data; swap with Retrofit call) ───────
        binding.tvCoffeeRetail.text = "₹680/kg"
        binding.tvCoffeeWholesale.text = "WS: ₹280"
        binding.tvWildflowerRetail.text = "₹520/kg"
        binding.tvWildflowerWholesale.text = "WS: ₹200"

        // ── Recent Harvests ───────────────────────────────────────────────────
        viewModel.recentEntries.observe(viewLifecycleOwner) { entries ->
            val adapter = RecentHarvestAdapter(entries)
            binding.rvRecentHarvests.adapter = adapter
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}