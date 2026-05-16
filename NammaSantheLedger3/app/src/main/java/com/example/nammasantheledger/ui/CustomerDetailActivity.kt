package com.example.nammasantheledger.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.nammasantheledger.R
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.appcompat.app.AlertDialog
import com.example.nammasantheledger.data.Transaction
import com.example.nammasantheledger.adapter.TransactionAdapter
import com.example.nammasantheledger.databinding.ActivityCustomerDetailBinding
import com.example.nammasantheledger.viewmodel.LedgerViewModel
import java.net.URLEncoder

class CustomerDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCustomerDetailBinding
    private val viewModel: LedgerViewModel by viewModels()
    private lateinit var adapter: TransactionAdapter
    private var customerId: Long = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCustomerDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        customerId = intent.getLongExtra("CUSTOMER_ID", -1)
        if (customerId == -1L) {
            finish()
            return
        }

        setupToolbar()
        setupRecyclerView()
        setupObservers()
        setupListeners()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { onBackPressed() }
    }

    private fun setupRecyclerView() {
        adapter = TransactionAdapter { transaction ->
            showDeleteTransactionDialog(transaction)
        }
        binding.rvTransactions.layoutManager = LinearLayoutManager(this)
        binding.rvTransactions.adapter = adapter
    }

    private fun showDeleteTransactionDialog(transaction: Transaction) {
        AlertDialog.Builder(this)
            .setTitle("Delete Transaction")
            .setMessage("Are you sure you want to delete this transaction?")
            .setPositiveButton("Delete") { _, _ ->
                viewModel.deleteTransaction(transaction)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun setupObservers() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                val customer = viewModel.getCustomerById(customerId)
                customer?.let {
                    binding.tvDetailName.text = it.name
                    binding.tvDetailMobile.text = it.mobile
                    binding.tvInitialLarge.text = it.name.take(1).uppercase()
                    // supportActionBar?.title = it.name
                }
            }
        }

        viewModel.getTransactionsByCustomer(customerId).observe(this) { transactions ->
            adapter.submitList(transactions)
        }

        viewModel.getTotalCreditForCustomer(customerId).observe(this) {
            updateBalance()
        }

        viewModel.getTotalPaymentForCustomer(customerId).observe(this) {
            updateBalance()
        }
    }

    private fun updateBalance() {
        val credit = viewModel.getTotalCreditForCustomer(customerId).value ?: 0.0
        val payment = viewModel.getTotalPaymentForCustomer(customerId).value ?: 0.0
        val balance = credit - payment

        binding.tvPendingBalance.text = String.format(java.util.Locale.getDefault(), "₹ %.2f", Math.abs(balance))

        if (balance > 0) {
            binding.tvPendingBalance.setTextColor(ContextCompat.getColor(this, R.color.credit_red))
            binding.tvBalanceLabel.text = getString(R.string.you_will_get)
            binding.tvBalanceLabel.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
        } else if (balance < 0) {
            binding.tvPendingBalance.setTextColor(ContextCompat.getColor(this, R.color.payment_green))
            binding.tvBalanceLabel.text = getString(R.string.you_will_give)
            binding.tvBalanceLabel.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
        } else {
            binding.tvPendingBalance.setTextColor(ContextCompat.getColor(this, R.color.text_primary))
            binding.tvBalanceLabel.text = getString(R.string.settled)
            binding.tvBalanceLabel.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
        }
    }

    private fun setupListeners() {
        binding.ivCall.setOnClickListener {
            lifecycleScope.launch {
                viewModel.getCustomerById(customerId)?.let {
                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${it.mobile}"))
                    startActivity(intent)
                }
            }
        }

        binding.btnGiveCredit.setOnClickListener {
            val intent = Intent(this, AddTransactionActivity::class.java)
            intent.putExtra("CUSTOMER_ID", customerId)
            intent.putExtra("TYPE", "Credit")
            startActivity(intent)
        }

        binding.btnGetPayment.setOnClickListener {
            val intent = Intent(this, AddTransactionActivity::class.java)
            intent.putExtra("CUSTOMER_ID", customerId)
            intent.putExtra("TYPE", "Payment")
            startActivity(intent)
        }

        binding.btnWhatsapp.setOnClickListener {
            sendWhatsappReminder()
        }

        binding.btnMilkEntry.setOnClickListener {
            val intent = Intent(this, AddTransactionActivity::class.java)
            intent.putExtra("CUSTOMER_ID", customerId)
            intent.putExtra("TYPE", "Milk Entry")
            startActivity(intent)
        }
    }

    private fun sendWhatsappReminder() {
        lifecycleScope.launch {
            val customer = viewModel.getCustomerById(customerId)
            val credit = viewModel.getTotalCreditForCustomer(customerId).value ?: 0.0
            val payment = viewModel.getTotalPaymentForCustomer(customerId).value ?: 0.0
            val balance = credit - payment

            customer?.let {
                val formattedBalance = String.format(java.util.Locale.getDefault(), "%.2f", Math.abs(balance))
                val statusText = if (balance > 0) "pending due" else if (balance < 0) "advance" else "settled"
                val message = if (balance == 0.0) {
                    "Hello ${it.name},\nYour account is fully settled. Thank you."
                } else {
                    "Hello ${it.name},\nThis is a reminder from Namma Santhe Ledger.\nYour $statusText amount is ₹$formattedBalance.\nThank you."
                }
                try {
                    val intent = Intent(Intent.ACTION_VIEW)
                    val url = "https://api.whatsapp.com/send?phone=91${it.mobile}&text=" + URLEncoder.encode(message, "UTF-8")
                    intent.data = Uri.parse(url)
                    startActivity(intent)
                } catch (e: Exception) {
                    Toast.makeText(this@CustomerDetailActivity, "WhatsApp not installed", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
