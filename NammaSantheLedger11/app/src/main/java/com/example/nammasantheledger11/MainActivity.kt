package com.example.nammasantheledger11

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Menu
import android.view.MenuItem
import android.view.View
import com.google.firebase.auth.FirebaseAuth
import java.util.Locale
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.nammasantheledger11.adapter.CustomerAdapter
import com.example.nammasantheledger11.databinding.ActivityMainBinding
import com.example.nammasantheledger11.viewmodel.LedgerViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: LedgerViewModel by viewModels()
    private lateinit var adapter: CustomerAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Check if user is logged in
        if (FirebaseAuth.getInstance().currentUser == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        setupRecyclerView()
        observeViewModel()
        setupListeners()
        setupScrollAnimation()
    }

    private fun setupScrollAnimation() {
        binding.rvCustomers.addOnScrollListener(object : androidx.recyclerview.widget.RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: androidx.recyclerview.widget.RecyclerView, dx: Int, dy: Int) {
                if (dy > 0 && binding.fabAddCustomer.isExtended) {
                    binding.fabAddCustomer.shrink()
                } else if (dy < 0 && !binding.fabAddCustomer.isExtended) {
                    binding.fabAddCustomer.extend()
                }
            }
        })
    }

    private fun setupRecyclerView() {
        adapter = CustomerAdapter { customerWithBalance ->
            val intent = Intent(this, CustomerDetailActivity::class.java)
            intent.putExtra("CUSTOMER_ID", customerWithBalance.customer.id)
            intent.putExtra("CUSTOMER_NAME", customerWithBalance.customer.name)
            intent.putExtra("CUSTOMER_MOBILE", customerWithBalance.customer.mobile)
            startActivity(intent)
        }
        binding.rvCustomers.layoutManager = LinearLayoutManager(this)
        binding.rvCustomers.adapter = adapter
    }

    private fun observeViewModel() {
        viewModel.allCustomers.observe(this) { customers ->
            adapter.submitList(customers)
            binding.emptyState.visibility = if (customers.isEmpty()) View.VISIBLE else View.GONE
        }

        viewModel.totalOutstanding.observe(this) { outstanding ->
            binding.tvTotalOutstanding.text = String.format(Locale.getDefault(), "₹%.2f", outstanding ?: 0.0)
        }

        viewModel.todayGave.observe(this) { gave ->
            binding.tvTodayGave.text = String.format(Locale.getDefault(), "₹%.2f", gave ?: 0.0)
            updateProgress()
        }

        viewModel.todayGot.observe(this) { got ->
            binding.tvTodayCollection.text = String.format(Locale.getDefault(), "₹%.2f", got ?: 0.0)
            updateProgress()
        }

        viewModel.customerCount.observe(this) { count ->
            binding.tvCustomerCount.text = getString(R.string.total_customers, count)
        }
    }

    private fun updateProgress() {
        val gave = viewModel.todayGave.value ?: 0.0
        val got = viewModel.todayGot.value ?: 0.0
        val total = gave + got
        if (total > 0) {
            val progress = ((got / total) * 100).toInt()
            binding.collectionProgress.progress = progress
        } else {
            binding.collectionProgress.progress = 0
        }
    }

    private fun setupListeners() {
        binding.fabAddCustomer.setOnClickListener {
            val intent = Intent(this, AddCustomerActivity::class.java)
            startActivity(intent)
        }

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.setSearchQuery(s.toString())
                binding.ivClearSearch.visibility = if (s.isNullOrEmpty()) View.GONE else View.VISIBLE
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.ivClearSearch.setOnClickListener {
            binding.etSearch.text.clear()
        }

        binding.chipGroupFilter.setOnCheckedStateChangeListener { _, checkedIds ->
            val checkedId = checkedIds.firstOrNull() ?: View.NO_ID
            when (checkedId) {
                R.id.chipAll -> viewModel.setFilter(LedgerViewModel.FilterType.ALL)
                R.id.chipPending -> viewModel.setFilter(LedgerViewModel.FilterType.PENDING)
                R.id.chipSettled -> viewModel.setFilter(LedgerViewModel.FilterType.SETTLED)
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_summary -> {
                startActivity(Intent(this, DailySummaryActivity::class.java))
                true
            }
            R.id.action_dairy_mode -> {
                startActivity(Intent(this, MilkDashboardActivity::class.java))
                true
            }
            R.id.action_export -> {
                exportData()
                true
            }
            R.id.action_logout -> {
                FirebaseAuth.getInstance().signOut()
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun exportData() {
        lifecycleScope.launch {
            val uri = viewModel.exportToCsv(this@MainActivity)
            if (uri != null) {
                val intent = Intent(Intent.ACTION_SEND)
                intent.type = "text/comma-separated-values"
                intent.putExtra(Intent.EXTRA_STREAM, uri)
                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                startActivity(Intent.createChooser(intent, getString(R.string.export_data)))
            } else {
                android.widget.Toast.makeText(this@MainActivity, R.string.export_failed, android.widget.Toast.LENGTH_SHORT).show()
            }
        }
    }
}
