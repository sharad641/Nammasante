package com.example.ledger.ui.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.ledger.R
import com.example.ledger.databinding.FragmentHomeBinding
import com.example.ledger.ui.adapter.CustomerAdapter
import com.example.ledger.viewmodel.LedgerViewModel
import java.util.*

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: LedgerViewModel by viewModels()
    private lateinit var adapter: CustomerAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupObservers()
        setupListeners()
    }

    private fun setupRecyclerView() {
        adapter = CustomerAdapter { customer ->
            val bundle = Bundle().apply {
                putLong("customerId", customer.id)
            }
            findNavController().navigate(R.id.action_homeFragment_to_customerDetailFragment, bundle)
        }
        binding.rvCustomers.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCustomers.adapter = adapter
    }

    private fun setupObservers() {
        viewModel.allCustomers.observe(viewLifecycleOwner) { customers ->
            adapter.submitList(customers)
        }

        viewModel.totalCreditAll.observe(viewLifecycleOwner) { totalCredit ->
            val credit = totalCredit ?: 0.0
            binding.tvTotalGave.text = "₹ ${String.format("%.2f", credit)}"
            updateTotalDue()
        }

        viewModel.totalPaymentAll.observe(viewLifecycleOwner) { totalPayment ->
            val payment = totalPayment ?: 0.0
            binding.tvTotalGot.text = "₹ ${String.format("%.2f", payment)}"
            updateTotalDue()
        }
    }

    private fun updateTotalDue() {
        val creditText = binding.tvTotalGave.text.toString().replace("₹ ", "").replace(",", "").toDoubleOrNull() ?: 0.0
        val paymentText = binding.tvTotalGot.text.toString().replace("₹ ", "").replace(",", "").toDoubleOrNull() ?: 0.0
        val due = creditText - paymentText
        binding.tvTotalCollectionDue.text = "₹ ${String.format("%.2f", due)}"
    }

    private fun setupListeners() {
        binding.fabAddCustomer.setOnClickListener {
            findNavController().navigate(R.id.action_homeFragment_to_addCustomerFragment)
        }

        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                if (newText != null) {
                    viewModel.searchCustomers(newText).observe(viewLifecycleOwner) { customers ->
                        adapter.submitList(customers)
                    }
                }
                return true
            }
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
