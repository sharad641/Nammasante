package com.example.nammasantheledger11

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.nammasantheledger11.data.Customer
import com.example.nammasantheledger11.data.MilkEntry
import com.example.nammasantheledger11.databinding.ActivityMilkEntryBinding
import com.example.nammasantheledger11.viewmodel.LedgerViewModel
import java.util.*

class MilkEntryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMilkEntryBinding
    private val viewModel: LedgerViewModel by viewModels()
    private var selectedCustomer: Customer? = null
    private var allCustomers: List<Customer> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMilkEntryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupTypeDropdown()
        observeCustomers()
        setupListeners()
        setupPresetChips()
    }

    private fun setupPresetChips() {
        binding.cgMorningPresets.setOnCheckedChangeListener { group, checkedId ->
            val chip = group.findViewById<com.google.android.material.chip.Chip>(checkedId)
            chip?.tag?.toString()?.let {
                binding.etMorning.setText(it)
            }
        }
        binding.cgEveningPresets.setOnCheckedChangeListener { group, checkedId ->
            val chip = group.findViewById<com.google.android.material.chip.Chip>(checkedId)
            chip?.tag?.toString()?.let {
                binding.etEvening.setText(it)
            }
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupTypeDropdown() {
        val types = arrayOf("Buffalo", "Cow", "Mixed")
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, types)
        binding.typeAutocomplete.setAdapter(adapter)
        binding.typeAutocomplete.setText(types[0], false)
    }

    private fun observeCustomers() {
        viewModel.allCustomers.observe(this) { customers ->
            allCustomers = customers.map { it.customer }
            val adapter = ArrayAdapter(
                this,
                android.R.layout.simple_dropdown_item_1line,
                allCustomers.map { it.name }
            )
            binding.customerAutocomplete.setAdapter(adapter)
            binding.customerAutocomplete.threshold = 1
            binding.customerAutocomplete.setOnItemClickListener { _, _, _, _ ->
                val name = binding.customerAutocomplete.text.toString()
                selectedCustomer = allCustomers.find { it.name == name }
                updateFieldsFromCustomer()
            }
        }
    }

    private fun updateFieldsFromCustomer() {
        selectedCustomer?.let { customer ->
            binding.etMorning.setText(customer.dailyMorningQuantity.toString())
            binding.etEvening.setText(customer.dailyEveningQuantity.toString())
            binding.etRate.setText(customer.ratePerLiter.toString())
            binding.typeAutocomplete.setText(customer.preferredMilkType, false)
            calculateTotal()
        }
    }

    private fun setupListeners() {
        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                calculateTotal()
            }
            override fun afterTextChanged(s: Editable?) {}
        }

        binding.etMorning.addTextChangedListener(watcher)
        binding.etEvening.addTextChangedListener(watcher)
        binding.etRate.addTextChangedListener(watcher)
        binding.etExtraAmount.addTextChangedListener(watcher)

        binding.btnSaveEntry.setOnClickListener {
            saveEntry()
        }
    }

    private fun calculateTotal() {
        val morning = binding.etMorning.text.toString().toFloatOrNull() ?: 0f
        val evening = binding.etEvening.text.toString().toFloatOrNull() ?: 0f
        val rate = binding.etRate.text.toString().toDoubleOrNull() ?: 0.0
        val extra = binding.etExtraAmount.text.toString().toDoubleOrNull() ?: 0.0
        val total = ((morning + evening) * rate) + extra
        binding.tvTotalAmount.text = String.format(Locale.getDefault(), "₹%.2f", total)
    }

    private fun saveEntry() {
        val customer = selectedCustomer
        if (customer == null) {
            Toast.makeText(this, "Please select a customer", Toast.LENGTH_SHORT).show()
            return
        }

        val morning = binding.etMorning.text.toString().toFloatOrNull() ?: 0f
        val evening = binding.etEvening.text.toString().toFloatOrNull() ?: 0f
        val rate = binding.etRate.text.toString().toDoubleOrNull() ?: 0.0
        val extra = binding.etExtraAmount.text.toString().toDoubleOrNull() ?: 0.0
        
        if (morning == 0f && evening == 0f && extra == 0.0) {
            Toast.makeText(this, "Enter quantity or extra amount", Toast.LENGTH_SHORT).show()
            return
        }

        val totalAmount = ((morning + evening) * rate) + extra

        val entry = MilkEntry(
            customerId = customer.id,
            date = System.currentTimeMillis(),
            morningQuantity = morning,
            eveningQuantity = evening,
            milkType = binding.typeAutocomplete.text.toString(),
            pricePerLiter = rate,
            extraItemsAmount = extra,
            notes = binding.etMilkNotes.text.toString(),
            totalAmount = totalAmount
        )

        viewModel.insertMilkEntry(entry)
        Toast.makeText(this, "Milk entry saved", Toast.LENGTH_SHORT).show()
        finish()
    }
}
