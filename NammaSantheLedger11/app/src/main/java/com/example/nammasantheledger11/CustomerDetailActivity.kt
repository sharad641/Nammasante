package com.example.nammasantheledger11

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.nammasantheledger11.adapter.MilkEntryAdapter
import com.example.nammasantheledger11.adapter.TransactionAdapter
import com.example.nammasantheledger11.databinding.ActivityCustomerDetailBinding
import com.example.nammasantheledger11.utils.PdfGenerator
import com.example.nammasantheledger11.viewmodel.LedgerViewModel
import com.google.android.material.tabs.TabLayout
import java.net.URLEncoder
import java.util.Locale

class CustomerDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCustomerDetailBinding
    private val viewModel: LedgerViewModel by viewModels()
    private lateinit var adapter: TransactionAdapter
    private lateinit var milkAdapter: MilkEntryAdapter
    private var customerId: Int = -1
    private var customerName: String = ""
    private var customerMobile: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCustomerDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        customerId = intent.getIntExtra("CUSTOMER_ID", -1)
        customerName = intent.getStringExtra("CUSTOMER_NAME") ?: ""
        customerMobile = intent.getStringExtra("CUSTOMER_MOBILE") ?: ""

        setupToolbar()
        setupRecyclerView()
        observeViewModel()
        setupClickListeners()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "" // Clear title to use custom layout
        
        binding.tvDetailName.text = customerName
        binding.tvDetailMobile.text = customerMobile
        binding.tvDetailInitial.text = if (customerName.isNotEmpty()) customerName[0].toString().uppercase() else "?"
    }

    private fun setupRecyclerView() {
        adapter = TransactionAdapter()
        binding.rvTransactions.layoutManager = LinearLayoutManager(this)
        binding.rvTransactions.adapter = adapter

        milkAdapter = MilkEntryAdapter()
        binding.rvMilkEntries.layoutManager = LinearLayoutManager(this)
        binding.rvMilkEntries.adapter = milkAdapter
    }

    private fun observeViewModel() {
        viewModel.getTransactionsByCustomer(customerId).observe(this) { transactions ->
            adapter.submitList(transactions)
        }

        viewModel.getMilkEntriesByCustomer(customerId).observe(this) { entries ->
            milkAdapter.submitList(entries)
        }

        viewModel.getCustomerBalance(customerId).observe(this) { balance ->
            val absBalance = Math.abs(balance ?: 0.0)
            binding.tvDetailBalance.text = String.format(Locale.getDefault(), "₹%.2f", absBalance)
            
            if ((balance ?: 0.0) >= 0) {
                binding.tvDetailBalance.setTextColor(getColor(R.color.credit_red))
            } else {
                binding.tvDetailBalance.setTextColor(getColor(R.color.payment_green))
            }
        }

        viewModel.getCustomerMilkBalance(customerId).observe(this) { balance ->
            binding.tvMilkBalance.text = String.format(Locale.getDefault(), "₹%.2f", balance ?: 0.0)
        }

        viewModel.getCustomerGeneralBalance(customerId).observe(this) { balance ->
            binding.tvGeneralBalance.text = String.format(Locale.getDefault(), "₹%.2f", balance ?: 0.0)
        }
    }

    private fun setupClickListeners() {
        binding.btnAddCredit.setOnClickListener {
            val intent = Intent(this, AddTransactionActivity::class.java)
            intent.putExtra("CUSTOMER_ID", customerId)
            intent.putExtra("TYPE", "CREDIT")
            startActivity(intent)
        }

        binding.btnAddPayment.setOnClickListener {
            val intent = Intent(this, AddTransactionActivity::class.java)
            intent.putExtra("CUSTOMER_ID", customerId)
            intent.putExtra("TYPE", "PAYMENT")
            startActivity(intent)
        }

        binding.btnWhatsApp.setOnClickListener {
            sendWhatsAppReminder()
        }

        binding.btnShareStatement.setOnClickListener {
            generateAndSharePdfReport()
        }
        
        binding.btnCall.setOnClickListener {
            if (customerMobile.isNotEmpty()) {
                val intent = Intent(Intent.ACTION_DIAL)
                intent.data = Uri.parse("tel:$customerMobile")
                startActivity(intent)
            }
        }

        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                when (tab?.position) {
                    0 -> {
                        binding.rvTransactions.visibility = android.view.View.VISIBLE
                        binding.rvMilkEntries.visibility = android.view.View.GONE
                    }
                    1 -> {
                        binding.rvTransactions.visibility = android.view.View.GONE
                        binding.rvMilkEntries.visibility = android.view.View.VISIBLE
                    }
                }
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun generateAndSharePdfReport() {
        val transactions = adapter.currentList
        if (transactions.isEmpty()) {
            Toast.makeText(this, R.string.no_transactions, Toast.LENGTH_SHORT).show()
            return
        }

        val uri = PdfGenerator.generateCustomerReport(
            this,
            customerName,
            customerMobile,
            transactions
        )

        if (uri != null) {
            val intent = Intent(Intent.ACTION_SEND)
            intent.type = "application/pdf"
            intent.putExtra(Intent.EXTRA_STREAM, uri)
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            startActivity(Intent.createChooser(intent, "Share PDF Report"))
        } else {
            Toast.makeText(this, "Failed to generate PDF", Toast.LENGTH_SHORT).show()
        }
    }

    private fun shareFullStatement() {
        val transactions = adapter.currentList
        if (transactions.isEmpty()) {
            Toast.makeText(this, R.string.no_transactions, Toast.LENGTH_SHORT).show()
            return
        }

        val statement = viewModel.generateStatement(this, customerName, transactions)
        val intent = Intent(Intent.ACTION_SEND)
        intent.type = "text/plain"
        intent.putExtra(Intent.EXTRA_TEXT, statement)
        startActivity(Intent.createChooser(intent, getString(R.string.share_via)))
    }

    private fun sendWhatsAppReminder() {
        val balance = binding.tvDetailBalance.text.toString()
        val message = getString(R.string.whatsapp_msg, customerName, balance)
        
        try {
            val url = "https://api.whatsapp.com/send?text=" + URLEncoder.encode(message, "UTF-8")
            val intent = Intent(Intent.ACTION_VIEW)
            intent.data = Uri.parse(url)
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, R.string.whatsapp_not_installed, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
