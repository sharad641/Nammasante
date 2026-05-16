package com.example.nammasantheledger.ui

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.nammasantheledger.data.Transaction
import com.example.nammasantheledger.databinding.ActivityAddTransactionBinding
import com.example.nammasantheledger.viewmodel.LedgerViewModel
import java.text.SimpleDateFormat
import java.util.*

class AddTransactionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddTransactionBinding
    private val viewModel: LedgerViewModel by viewModels()
    private var customerId: Long = -1
    private var transactionType: String = "Credit"
    private var selectedDate = Calendar.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddTransactionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        customerId = intent.getLongExtra("CUSTOMER_ID", -1)
        transactionType = intent.getStringExtra("TYPE") ?: "Credit"

        if (customerId == -1L) {
            finish()
            return
        }

        setupToolbar()
        setupUI()
        setupListeners()
    }

    private fun setupUI() {
        if (transactionType == "Milk Entry") {
            binding.tilQuantity.visibility = android.view.View.VISIBLE
        }
        updateDateLabel()
    }

    private fun updateDateLabel() {
        val format = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        binding.etDate.setText(format.format(selectedDate.time))
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Add $transactionType"
        binding.toolbar.setNavigationOnClickListener { onBackPressed() }
        
        // Match button color to transaction type
        val color = if (transactionType == "Credit" || transactionType == "Milk Entry") {
            resources.getColor(com.example.nammasantheledger.R.color.credit_red, theme)
        } else {
            resources.getColor(com.example.nammasantheledger.R.color.payment_green, theme)
        }
        binding.btnSaveTransaction.backgroundTintList = android.content.res.ColorStateList.valueOf(color)
    }

    private fun setupListeners() {
        binding.etDate.setOnClickListener {
            showDatePicker()
        }

        binding.btnSaveTransaction.setOnClickListener {
            saveTransaction()
        }
    }

    private fun showDatePicker() {
        val datePickerDialog = DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                selectedDate.set(Calendar.YEAR, year)
                selectedDate.set(Calendar.MONTH, month)
                selectedDate.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                updateDateLabel()
            },
            selectedDate.get(Calendar.YEAR),
            selectedDate.get(Calendar.MONTH),
            selectedDate.get(Calendar.DAY_OF_MONTH)
        )
        datePickerDialog.show()
    }

    private fun saveTransaction() {
        val amountStr = binding.etAmount.text.toString().trim()
        val quantityStr = binding.etQuantity.text.toString().trim()
        val notes = binding.etNotes.text.toString().trim()

        if (amountStr.isEmpty()) {
            Toast.makeText(this, "Please enter amount", Toast.LENGTH_SHORT).show()
            return
        }

        val amount = amountStr.toDouble()
        val quantity = quantityStr.toDoubleOrNull() ?: 0.0
        
        val transaction = Transaction(
            customerId = customerId,
            amount = amount,
            quantity = quantity,
            type = transactionType,
            notes = if (notes.isEmpty()) null else notes,
            date = selectedDate.timeInMillis
        )

        viewModel.insertTransaction(transaction)
        Toast.makeText(this, "Transaction saved", Toast.LENGTH_SHORT).show()
        finish()
    }
}
