package com.example.ledger.ui.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.ledger.data.model.Customer
import com.example.ledger.databinding.ItemCustomerBinding
import java.util.*

class CustomerAdapter(private val onCustomerClick: (Customer) -> Unit) :
    ListAdapter<Customer, CustomerAdapter.CustomerViewHolder>(CustomerDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CustomerViewHolder {
        val binding = ItemCustomerBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CustomerViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CustomerViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class CustomerViewHolder(private val binding: ItemCustomerBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(customer: Customer) {
            binding.tvCustomerName.text = customer.name
            binding.tvPhoneNumber.text = customer.mobile
            binding.tvPendingDue.text = "₹ ${String.format("%.2f", customer.totalDue)}"
            
            // Set initials
            val initials = customer.name.split(" ")
                .filter { it.isNotEmpty() }
                .take(2)
                .map { it[0].uppercaseChar() }
                .joinToString("")
            binding.tvAvatarInitials.text = initials

            // Status color and text
            if (customer.totalDue > 0) {
                binding.tvStatus.text = "Pending"
                binding.tvStatus.setTextColor(Color.parseColor("#D93025")) // Red
                binding.tvPendingDue.setTextColor(Color.parseColor("#D93025"))
            } else {
                binding.tvStatus.text = "Settled"
                binding.tvStatus.setTextColor(Color.parseColor("#1E8E3E")) // Green
                binding.tvPendingDue.setTextColor(Color.parseColor("#1E8E3E"))
            }

            binding.root.setOnClickListener {
                onCustomerClick(customer)
            }
        }
    }

    class CustomerDiffCallback : DiffUtil.ItemCallback<Customer>() {
        override fun areItemsTheSame(oldItem: Customer, newItem: Customer): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Customer, newItem: Customer): Boolean {
            return oldItem == newItem
        }
    }
}
