package com.example.nammasantheledger11.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.nammasantheledger11.data.MilkEntry
import com.example.nammasantheledger11.databinding.ItemMilkEntryBinding
import java.text.SimpleDateFormat
import java.util.*

class MilkEntryAdapter : ListAdapter<MilkEntry, MilkEntryAdapter.MilkViewHolder>(MilkDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MilkViewHolder {
        val binding = ItemMilkEntryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MilkViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MilkViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class MilkViewHolder(private val binding: ItemMilkEntryBinding) : RecyclerView.ViewHolder(binding.root) {
        private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

        fun bind(entry: MilkEntry) {
            val context = itemView.context
            binding.tvDate.text = dateFormat.format(Date(entry.date))
            binding.tvMilkDetails.text = context.getString(
                com.example.nammasantheledger11.R.string.milk_details_format,
                entry.morningQuantity,
                entry.eveningQuantity
            )
            binding.tvMilkType.text = entry.milkType
            binding.tvAmount.text = String.format(Locale.getDefault(), "₹%.2f", entry.totalAmount)
            
            if (entry.isPaid) {
                binding.tvStatus.text = context.getString(com.example.nammasantheledger11.R.string.paid_status)
                binding.tvStatus.setTextColor(context.getColor(com.example.nammasantheledger11.R.color.payment_green))
            } else {
                binding.tvStatus.text = context.getString(com.example.nammasantheledger11.R.string.unpaid_status)
                binding.tvStatus.setTextColor(context.getColor(com.example.nammasantheledger11.R.color.credit_red))
            }
        }
    }

    class MilkDiffCallback : DiffUtil.ItemCallback<MilkEntry>() {
        override fun areItemsTheSame(oldItem: MilkEntry, newItem: MilkEntry): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: MilkEntry, newItem: MilkEntry): Boolean {
            return oldItem == newItem
        }
    }
}
