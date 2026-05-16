package com.example.nammasantheledger.ui

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.nammasantheledger.data.Customer
import com.example.nammasantheledger.databinding.ActivityAddCustomerBinding
import com.example.nammasantheledger.viewmodel.LedgerViewModel

class AddCustomerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddCustomerBinding
    private val viewModel: LedgerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddCustomerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupListeners()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { onBackPressed() }
    }

    private fun setupListeners() {
        binding.btnSave.setOnClickListener {
            saveCustomer()
        }
    }

    private fun saveCustomer() {
        val name = binding.etName.text.toString().trim()
        val mobile = binding.etMobile.text.toString().trim()
        val address = binding.etAddress.text.toString().trim()
        val morningQty = binding.etMorningQty.text.toString().toDoubleOrNull() ?: 0.0
        val eveningQty = binding.etEveningQty.text.toString().toDoubleOrNull() ?: 0.0
        val rate = binding.etRate.text.toString().toDoubleOrNull() ?: 0.0

        if (name.isEmpty() || mobile.isEmpty()) {
            Toast.makeText(this, "Please enter name and mobile number", Toast.LENGTH_SHORT).show()
            return
        }

        val customer = Customer(
            name = name,
            mobile = mobile,
            address = if (address.isEmpty()) null else address,
            morningQty = morningQty,
            eveningQty = eveningQty,
            ratePerLiter = rate
        )

        viewModel.insertCustomer(customer)
        Toast.makeText(this, "Customer saved successfully", Toast.LENGTH_SHORT).show()
        finish()
    }
}
