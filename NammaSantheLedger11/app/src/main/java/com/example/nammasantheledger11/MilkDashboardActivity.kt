package com.example.nammasantheledger11

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.nammasantheledger11.adapter.MilkEntryAdapter
import com.example.nammasantheledger11.databinding.ActivityMilkDashboardBinding
import com.example.nammasantheledger11.viewmodel.LedgerViewModel
import java.util.Locale

class MilkDashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMilkDashboardBinding
    private val viewModel: LedgerViewModel by viewModels()
    private lateinit var adapter: MilkEntryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMilkDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupRecyclerView()
        observeViewModel()
        setupListeners()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupRecyclerView() {
        adapter = MilkEntryAdapter()
        binding.rvTodayEntries.layoutManager = LinearLayoutManager(this)
        binding.rvTodayEntries.adapter = adapter
    }

    private fun observeViewModel() {
        viewModel.getTodayMilkEntries().observe(this) { entries ->
            adapter.submitList(entries)
            
            val morningTotal = entries.sumOf { it.morningQuantity.toDouble() }
            val eveningTotal = entries.sumOf { it.eveningQuantity.toDouble() }
            val amountTotal = entries.sumOf { it.totalAmount }

            binding.tvTodayMilkTotal.text = String.format(Locale.getDefault(), "₹%.2f", amountTotal)
            binding.tvMorningQty.text = String.format(Locale.getDefault(), "%.1f L", morningTotal)
            binding.tvEveningQty.text = String.format(Locale.getDefault(), "%.1f L", eveningTotal)
        }
    }

    private fun setupListeners() {
        binding.fabAddMilkEntry.setOnClickListener {
            val intent = Intent(this, MilkEntryActivity::class.java)
            startActivity(intent)
        }

        binding.fabBulkEntry.setOnClickListener {
            val intent = Intent(this, BulkMilkEntryActivity::class.java)
            startActivity(intent)
        }
    }
}
