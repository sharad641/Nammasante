package com.example.nammasantheledger11

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.nammasantheledger11.data.Transaction
import com.example.nammasantheledger11.databinding.ActivityAddTransactionBinding
import com.example.nammasantheledger11.viewmodel.LedgerViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddTransactionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddTransactionBinding
    private val viewModel: LedgerViewModel by viewModels()
    private var customerId: Int = -1
    private var selectedDate: Calendar = Calendar.getInstance()
    private val dateFormatter = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddTransactionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        customerId = intent.getIntExtra("CUSTOMER_ID", -1)
        val type = intent.getStringExtra("TYPE") ?: "CREDIT"

        val isCredit = type == "CREDIT"
        supportActionBar?.title = if (isCredit) getString(R.string.add_udari_title) else getString(R.string.add_payment_title)
        
        // Update Save button color and text based on type
        if (isCredit) {
            binding.btnTypeCredit.isChecked = true
            updateUiForType(true)
        } else {
            binding.btnTypePayment.isChecked = true
            updateUiForType(false)
        }

        binding.toggleType.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                updateUiForType(checkedId == R.id.btnTypeCredit)
            }
        }

        binding.tvDateDisplay.text = dateFormatter.format(selectedDate.time)

        setupQuickAmounts()

        binding.llDatePicker.setOnClickListener {
            showDatePicker()
        }

        binding.btnSaveTransaction.setOnClickListener {
            saveTransaction()
        }
    }

    private fun updateUiForType(isCredit: Boolean) {
        if (isCredit) {
            binding.btnSaveTransaction.setBackgroundColor(getColor(R.color.credit_red))
            binding.btnSaveTransaction.text = getString(R.string.save_transaction_gave)
            supportActionBar?.title = getString(R.string.add_udari_title)
        } else {
            binding.btnSaveTransaction.setBackgroundColor(getColor(R.color.payment_green))
            binding.btnSaveTransaction.text = getString(R.string.save_transaction_got)
            supportActionBar?.title = getString(R.string.add_payment_title)
        }
    }

    private fun setupQuickAmounts() {
        binding.cgQuickAmounts.setOnCheckedStateChangeListener { group, checkedIds ->
            if (checkedIds.isNotEmpty()) {
                val chip = group.findViewById<com.google.android.material.chip.Chip>(checkedIds[0])
                val amountToAdd = chip.tag.toString().toDoubleOrNull() ?: 0.0
                val currentText = binding.etAmount.text.toString()
                val currentAmount = if (currentText.isEmpty()) 0.0 else currentText.toDoubleOrNull() ?: 0.0
                
                binding.etAmount.setText(String.format(Locale.US, "%.0f", currentAmount + amountToAdd))
                group.clearCheck()
                // Move cursor to end
                binding.etAmount.setSelection(binding.etAmount.text?.length ?: 0)
            }
        }
    }

    private fun showDatePicker() {
        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                selectedDate.set(Calendar.YEAR, year)
                selectedDate.set(Calendar.MONTH, month)
                selectedDate.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                binding.tvDateDisplay.text = dateFormatter.format(selectedDate.time)
            },
            selectedDate.get(Calendar.YEAR),
            selectedDate.get(Calendar.MONTH),
            selectedDate.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun saveTransaction() {
        val amountStr = binding.etAmount.text.toString()
        if (amountStr.isEmpty()) {
            binding.etAmount.error = getString(R.string.amount_required)
            return
        }

        val amount = amountStr.toDouble()
        val type = if (binding.btnTypeCredit.isChecked) "CREDIT" else "PAYMENT"
        val notes = binding.etNotes.text.toString()

        val transaction = Transaction(
            customerId = customerId,
            amount = amount,
            type = type,
            category = "GENERAL",
            notes = notes,
            date = selectedDate.timeInMillis
        )

        viewModel.insertTransaction(transaction)
        Toast.makeText(this, R.string.transaction_saved, Toast.LENGTH_SHORT).show()
        finish()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
