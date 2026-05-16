package com.example.nammasantheledger11

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.nammasantheledger11.data.Customer
import com.example.nammasantheledger11.databinding.ActivityAddCustomerBinding
import com.example.nammasantheledger11.viewmodel.LedgerViewModel

import android.content.Intent
import android.provider.ContactsContract
import android.text.Editable
import android.text.TextWatcher
import android.widget.ArrayAdapter
import androidx.activity.result.contract.ActivityResultContracts

class AddCustomerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddCustomerBinding
    private val viewModel: LedgerViewModel by viewModels()

    private val contactPickerLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val contactUri = result.data?.data ?: return@registerForActivityResult
            val cursor = contentResolver.query(contactUri, null, null, null, null)
            cursor?.use {
                if (it.moveToFirst()) {
                    val nameIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                    val numberIndex = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                    
                    val name = it.getString(nameIndex)
                    var number = it.getString(numberIndex)
                    
                    // Clean the number (remove spaces, dashes, etc.)
                    number = number.replace(Regex("[^0-9]"), "")
                    if (number.length > 10) {
                        number = number.takeLast(10)
                    }

                    binding.etName.setText(name)
                    binding.etMobile.setText(number)
                    
                    // Clear errors if any
                    binding.tilName.error = null
                    binding.tilMobile.error = null
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddCustomerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        setupInputValidation()
        setupMilkGroupDropdown()
        
        binding.tilMobile.setEndIconOnClickListener {
            val intent = Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI)
            contactPickerLauncher.launch(intent)
        }

        binding.btnSave.setOnClickListener {
            saveCustomer()
        }
    }

    private fun setupInputValidation() {
        binding.etName.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                binding.tilName.error = null
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.etMobile.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (s?.length ?: 0 > 10) {
                    binding.tilMobile.error = "Max 10 digits allowed"
                } else {
                    binding.tilMobile.error = null
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun setupMilkGroupDropdown() {
        val groups = arrayOf("Morning Delivery", "Evening Delivery", "Both Morning & Evening", "Area 1 Route", "Area 2 Route")
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, groups)
        binding.etGroup.setAdapter(adapter)
    }

    private fun saveCustomer() {
        val name = binding.etName.text.toString().trim()
        val mobile = binding.etMobile.text.toString().trim()
        val group = binding.etGroup.text.toString()
        val morningQty = binding.etMorningQty.text.toString().toFloatOrNull() ?: 0f
        val eveningQty = binding.etEveningQty.text.toString().toFloatOrNull() ?: 0f
        val rate = binding.etRate.text.toString().toDoubleOrNull() ?: 0.0

        if (name.isEmpty()) {
            binding.tilName.error = getString(R.string.name_required)
            binding.etName.requestFocus()
            return
        } else {
            binding.tilName.error = null
        }

        if (mobile.isNotEmpty() && mobile.length < 10) {
            binding.tilMobile.error = "Enter a valid 10-digit mobile number"
            binding.etMobile.requestFocus()
            return
        } else {
            binding.tilMobile.error = null
        }

        val customer = Customer(
            name = name, 
            mobile = if (mobile.isEmpty()) null else mobile,
            milkDeliveryGroup = if (group.isEmpty()) null else group,
            dailyMorningQuantity = morningQty,
            dailyEveningQuantity = eveningQty,
            ratePerLiter = rate
        )
        viewModel.insertCustomer(customer)
        Toast.makeText(this, R.string.customer_added, Toast.LENGTH_SHORT).show()
        finish()
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
