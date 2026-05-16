package com.example.nammasantheledger.ui

import android.os.Bundle
import android.view.MenuItem
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.nammasantheledger.databinding.ActivityDailySummaryBinding
import com.example.nammasantheledger.viewmodel.LedgerViewModel

class DailySummaryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDailySummaryBinding
    private val viewModel: LedgerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDailySummaryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupObservers()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Daily Summary"
    }

    private fun setupObservers() {
        viewModel.getTodayCredit().observe(this) { credit ->
            binding.tvTodayCredit.text = String.format(java.util.Locale.getDefault(), "₹ %.2f", credit ?: 0.0)
            updateNetBalance()
        }

        viewModel.getTodayPayment().observe(this) { payment ->
            binding.tvTodayPayment.text = String.format(java.util.Locale.getDefault(), "₹ %.2f", payment ?: 0.0)
            updateNetBalance()
        }

        viewModel.customerCount.observe(this) { count ->
            binding.tvActiveCustomers.text = count.toString()
        }
    }

    private fun updateNetBalance() {
        val credit = extractAmount(binding.tvTodayCredit.text.toString())
        val payment = extractAmount(binding.tvTodayPayment.text.toString())
        val net = payment - credit
        binding.tvNetBalance.text = String.format(java.util.Locale.getDefault(), "₹ %.2f", net)
        
        if (net >= 0) {
            binding.tvNetBalance.setTextColor(androidx.core.content.ContextCompat.getColor(this, android.R.color.holo_green_dark))
        } else {
            binding.tvNetBalance.setTextColor(androidx.core.content.ContextCompat.getColor(this, android.R.color.holo_red_dark))
        }
    }

    private fun extractAmount(text: String): Double {
        return text.replace("₹ ", "").replace(",", "").toDoubleOrNull() ?: 0.0
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}
