package com.example.nammasantheledger11.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.nammasantheledger11.data.CustomerWithBalance
import com.example.nammasantheledger11.databinding.ItemCustomerBinding

class CustomerAdapter(private val onItemClick: (CustomerWithBalance) -> Unit) :
    ListAdapter<CustomerWithBalance, CustomerAdapter.CustomerViewHolder>(CustomerDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CustomerViewHolder {
        val binding = ItemCustomerBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CustomerViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CustomerViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class CustomerViewHolder(private val binding: ItemCustomerBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: CustomerWithBalance) {
            val customer = item.customer
            binding.tvCustomerName.text = customer.name
            binding.tvMobile.text = customer.mobile ?: "No Mobile"
            
            // Set initial avatar with a consistent color based on name
            val name = customer.name
            binding.tvInitial.text = if (name.isNotEmpty()) name[0].toString().uppercase() else "?"
            
            // Generate a background color for the avatar
            val colors = listOf("#E3F2FD", "#F1F8E9", "#FFF3E0", "#F3E5F5", "#E8EAF6", "#EFEBE9")
            val colorIndex = Math.abs(name.hashCode()) % colors.size
            val baseColor = android.graphics.Color.parseColor(colors[colorIndex])
            binding.avatarContainer.backgroundTintList = android.content.res.ColorStateList.valueOf(baseColor)
            
            // Darken the text color for contrast
            val hsv = FloatArray(3)
            android.graphics.Color.colorToHSV(baseColor, hsv)
            hsv[2] *= 0.6f // Reduce brightness
            binding.tvInitial.setTextColor(android.graphics.Color.HSVToColor(hsv))
            
            val balance = item.balance ?: 0.0
            val context = binding.root.context
            
            // Khatabook Style: absolute amount with label
            binding.tvBalance.text = String.format(java.util.Locale.getDefault(), "₹%,.0f", Math.abs(balance))
            
            if (balance > 0) {
                binding.tvBalance.setTextColor(context.getColor(com.example.nammasantheledger11.R.color.credit_red))
                binding.tvStatusLabel.text = context.getString(com.example.nammasantheledger11.R.string.you_will_get)
                binding.tvStatusLabel.setTextColor(context.getColor(com.example.nammasantheledger11.R.color.text_secondary))
            } else if (balance < 0) {
                binding.tvBalance.setTextColor(context.getColor(com.example.nammasantheledger11.R.color.payment_green))
                binding.tvStatusLabel.text = context.getString(com.example.nammasantheledger11.R.string.you_will_give)
                binding.tvStatusLabel.setTextColor(context.getColor(com.example.nammasantheledger11.R.color.text_secondary))
            } else {
                binding.tvBalance.text = "₹0"
                binding.tvBalance.setTextColor(context.getColor(com.example.nammasantheledger11.R.color.text_secondary))
                binding.tvStatusLabel.text = context.getString(com.example.nammasantheledger11.R.string.settled)
                binding.tvStatusLabel.setTextColor(context.getColor(com.example.nammasantheledger11.R.color.text_hint))
            }

            binding.root.setOnClickListener { onItemClick(item) }
        }
    }

    class CustomerDiffCallback : DiffUtil.ItemCallback<CustomerWithBalance>() {
        override fun areItemsTheSame(oldItem: CustomerWithBalance, newItem: CustomerWithBalance): Boolean {
            return oldItem.customer.id == newItem.customer.id
        }

        override fun areContentsTheSame(oldItem: CustomerWithBalance, newItem: CustomerWithBalance): Boolean {
            return oldItem == newItem
        }
    }
}
