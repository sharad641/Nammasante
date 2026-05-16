package com.example.nammasantheledger.ui

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.recyclerview.widget.LinearLayoutManager
import android.widget.Toast
import com.example.nammasantheledger.R
import com.example.nammasantheledger.adapter.CustomerAdapter
import com.example.nammasantheledger.databinding.ActivityMainBinding
import com.example.nammasantheledger.viewmodel.LedgerViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: LedgerViewModel by viewModels()
    private lateinit var adapter: CustomerAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupBottomNavigation()
        setupRecyclerView()
        setupObservers()
        setupListeners()
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_customers -> true
                R.id.nav_reports -> {
                    startActivity(Intent(this, DailySummaryActivity::class.java))
                    false
                }
                R.id.nav_more -> {
                    startActivity(Intent(this, MoreActivity::class.java))
                    false
                }
                else -> false
            }
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        binding.toolbar.setOnMenuItemClickListener {
            if (it.itemId == com.example.nammasantheledger.R.id.action_summary) {
                startActivity(Intent(this, DailySummaryActivity::class.java))
                true
            } else {
                false
            }
        }
    }

    override fun onCreateOptionsMenu(menu: android.view.Menu): Boolean {
        return true
    }

    private fun filterCustomers(query: String) {
        viewModel.searchCustomers(query).observe(this) { customers ->
            adapter.submitList(customers)
        }
    }

    private fun setupRecyclerView() {
        adapter = CustomerAdapter { customer ->
            val intent = Intent(this, CustomerDetailActivity::class.java)
            intent.putExtra("CUSTOMER_ID", customer.id)
            startActivity(intent)
        }
        binding.rvCustomers.layoutManager = LinearLayoutManager(this)
        binding.rvCustomers.adapter = adapter
    }

    private fun setupObservers() {
        viewModel.allCustomers.observe(this) { customers ->
            adapter.submitList(customers)
            binding.llEmptyState.visibility = if (customers.isEmpty()) android.view.View.VISIBLE else android.view.View.GONE
        }

        viewModel.totalCredit.observe(this) { credit ->
            binding.tvTotalCredit.text = String.format(java.util.Locale.getDefault(), "₹ %.2f", credit ?: 0.0)
        }

        viewModel.totalPayment.observe(this) { payment ->
            binding.tvTotalReceived.text = String.format(java.util.Locale.getDefault(), "₹ %.2f", payment ?: 0.0)
        }
    }

    private fun setupListeners() {
        binding.searchViewMain.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                filterCustomers(newText ?: "")
                return true
            }
        })

        binding.fabAddCustomer.setOnClickListener {
            startActivity(Intent(this, AddCustomerActivity::class.java))
        }

        binding.chipGroupFilters.setOnCheckedStateChangeListener { _, checkedIds ->
            val checkedId = checkedIds.firstOrNull() ?: R.id.chipAll
            when (checkedId) {
                R.id.chipAll -> {
                    viewModel.allCustomers.observe(this) { adapter.submitList(it) }
                }
                R.id.chipPending -> {
                    viewModel.allCustomers.observe(this) { list ->
                        adapter.submitList(list.filter { it.balance != 0.0 })
                    }
                }
                R.id.chipSettled -> {
                    viewModel.allCustomers.observe(this) { list ->
                        adapter.submitList(list.filter { it.balance == 0.0 })
                    }
                }
            }
        }

        binding.llViewReports.setOnClickListener {
            startActivity(Intent(this, DailySummaryActivity::class.java))
        }
    }
}
