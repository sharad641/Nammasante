package com.example.nammasantheledger.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import androidx.core.content.ContextCompat
import com.example.nammasantheledger.R
import com.example.nammasantheledger.data.Customer
import com.example.nammasantheledger.databinding.CustomerItemBinding
import java.util.Locale

class CustomerAdapter(private val onItemClick: (Customer) -> Unit) :
    ListAdapter<Customer, CustomerAdapter.CustomerViewHolder>(CustomerDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CustomerViewHolder {
        val binding = CustomerItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CustomerViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CustomerViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class CustomerViewHolder(private val binding: CustomerItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(customer: Customer) {
            binding.tvCustomerName.text = customer.name
            binding.tvInitial.text = customer.name.take(1).uppercase(Locale.getDefault())
            
            val balance = customer.balance
            binding.tvCustomerBalance.text = String.format(Locale.getDefault(), "₹ %.2f", Math.abs(balance))
            
            when {
                balance > 0 -> {
                    binding.tvCustomerBalanceStatus.text = binding.root.context.getString(R.string.you_will_get)
                    binding.tvCustomerBalance.setTextColor(ContextCompat.getColor(binding.root.context, R.color.credit_red))
                }
                balance < 0 -> {
                    binding.tvCustomerBalanceStatus.text = binding.root.context.getString(R.string.you_will_give)
                    binding.tvCustomerBalance.setTextColor(ContextCompat.getColor(binding.root.context, R.color.payment_green))
                }
                else -> {
                    binding.tvCustomerBalanceStatus.text = binding.root.context.getString(R.string.settled)
                    binding.tvCustomerBalance.setTextColor(ContextCompat.getColor(binding.root.context, R.color.text_secondary))
                }
            }

            binding.root.setOnClickListener { onItemClick(customer) }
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
