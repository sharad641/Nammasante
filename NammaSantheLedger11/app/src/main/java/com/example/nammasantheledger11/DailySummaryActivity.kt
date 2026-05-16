package com.example.nammasantheledger11

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.nammasantheledger11.databinding.ActivityDailySummaryBinding
import com.example.nammasantheledger11.viewmodel.LedgerViewModel

class DailySummaryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDailySummaryBinding
    private val viewModel: LedgerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDailySummaryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        viewModel.todaySummary.observe(this) { summary ->
            binding.tvSummaryTodayCredit.text = "₹${summary.credit}"
            binding.tvSummaryTodayPayment.text = "₹${summary.payment}"
            binding.tvSummaryNetBalance.text = "₹${summary.credit - summary.payment}"
        }

        viewModel.totalOutstanding.observe(this) { outstanding ->
            binding.tvSummaryTotalOutstanding.text = "₹${outstanding ?: 0.0}"
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
