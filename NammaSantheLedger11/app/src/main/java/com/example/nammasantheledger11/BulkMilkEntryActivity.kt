package com.example.nammasantheledger11

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.nammasantheledger11.data.Customer
import com.example.nammasantheledger11.data.MilkEntry
import com.example.nammasantheledger11.databinding.ActivityBulkMilkEntryBinding
import com.example.nammasantheledger11.databinding.ItemBulkMilkEntryBinding
import com.example.nammasantheledger11.viewmodel.LedgerViewModel

class BulkMilkEntryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBulkMilkEntryBinding
    private val viewModel: LedgerViewModel by viewModels()
    private lateinit var adapter: BulkEntryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBulkMilkEntryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupRecyclerView()
        observeViewModel()

        binding.btnSaveBulk.setOnClickListener {
            saveEntries()
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupRecyclerView() {
        adapter = BulkEntryAdapter()
        binding.rvBulkCustomers.layoutManager = LinearLayoutManager(this)
        binding.rvBulkCustomers.adapter = adapter
    }

    private fun observeViewModel() {
        viewModel.allCustomers.observe(this) { customersWithBalance ->
            // Filter only customers with active subscriptions or who usually take milk
            val milkCustomers = customersWithBalance
                .map { it.customer }
                .filter { it.isSubscriptionActive || it.dailyMorningQuantity > 0 || it.dailyEveningQuantity > 0 }
            
            adapter.setCustomers(milkCustomers)
        }
        
        binding.chipGroupTime.setOnCheckedChangeListener { _, checkedId ->
            adapter.setIsMorning(checkedId == R.id.chipMorning)
        }
    }

    private fun saveEntries() {
        val entries = adapter.getEntries()
        if (entries.isEmpty()) {
            Toast.makeText(this, "No entries to save", Toast.LENGTH_SHORT).show()
            return
        }

        entries.forEach { viewModel.insertMilkEntry(it) }
        Toast.makeText(this, "Saved ${entries.size} entries", Toast.LENGTH_SHORT).show()
        finish()
    }

    inner class BulkEntryAdapter : RecyclerView.Adapter<BulkEntryAdapter.ViewHolder>() {
        private var customers: List<Customer> = emptyList()
        private var isMorning: Boolean = true
        private val quantities = mutableMapOf<Int, Float>()
        private val deliveryStatus = mutableMapOf<Int, Boolean>()

        fun setCustomers(list: List<Customer>) {
            this.customers = list
            list.forEach { 
                quantities[it.id] = if (isMorning) it.dailyMorningQuantity else it.dailyEveningQuantity
                deliveryStatus[it.id] = true
            }
            notifyDataSetChanged()
        }

        fun setIsMorning(morning: Boolean) {
            this.isMorning = morning
            customers.forEach { 
                quantities[it.id] = if (isMorning) it.dailyMorningQuantity else it.dailyEveningQuantity
            }
            notifyDataSetChanged()
        }

        fun getEntries(): List<MilkEntry> {
            val today = System.currentTimeMillis()
            return customers.filter { deliveryStatus[it.id] == true && (quantities[it.id] ?: 0f) > 0f }.map { customer ->
                MilkEntry(
                    customerId = customer.id,
                    date = today,
                    morningQuantity = if (isMorning) quantities[customer.id] ?: 0f else 0f,
                    eveningQuantity = if (!isMorning) quantities[customer.id] ?: 0f else 0f,
                    milkType = customer.preferredMilkType,
                    pricePerLiter = customer.ratePerLiter,
                    totalAmount = (quantities[customer.id] ?: 0f) * customer.ratePerLiter,
                    isPaid = false
                )
            }
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val binding = ItemBulkMilkEntryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            return ViewHolder(binding)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            holder.bind(customers[position])
        }

        override fun getItemCount() = customers.size

        inner class ViewHolder(private val binding: ItemBulkMilkEntryBinding) : RecyclerView.ViewHolder(binding.root) {
            fun bind(customer: Customer) {
                binding.tvCustomerName.text = customer.name
                val defaultQty = if (isMorning) customer.dailyMorningQuantity else customer.dailyEveningQuantity
                binding.tvDefaultQty.text = binding.root.context.getString(R.string.default_qty_label, defaultQty)
                
                binding.etQuantity.setText(quantities[customer.id]?.toString() ?: "0.0")
                binding.cbIsDelivered.isChecked = deliveryStatus[customer.id] ?: true

                binding.etQuantity.doAfterTextChanged {
                    quantities[customer.id] = it?.toString()?.toFloatOrNull() ?: 0f
                }

                binding.cbIsDelivered.setOnCheckedChangeListener { _, isChecked ->
                    deliveryStatus[customer.id] = isChecked
                    binding.etQuantity.isEnabled = isChecked
                }
            }
        }
    }
}
