package com.example.nammasantheledger11.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.nammasantheledger11.data.Transaction
import com.example.nammasantheledger11.databinding.ItemTransactionBinding
import java.text.SimpleDateFormat
import java.util.*

class TransactionAdapter :
    ListAdapter<Transaction, TransactionAdapter.TransactionViewHolder>(TransactionDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val binding = ItemTransactionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TransactionViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class TransactionViewHolder(private val binding: ItemTransactionBinding) :
        RecyclerView.ViewHolder(binding.root) {
        
        private val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())

        fun bind(transaction: Transaction) {
            val context = binding.root.context
            
            binding.tvTransactionDate.text = dateFormat.format(Date(transaction.date))
            binding.tvTransactionNotes.text = if (transaction.notes.isNullOrEmpty()) "No notes" else transaction.notes
            binding.tvTransactionAmount.text = String.format(Locale.getDefault(), "₹%.2f", transaction.amount)

            if (transaction.type == "CREDIT") {
                binding.tvTransactionAmount.setTextColor(context.getColor(com.example.nammasantheledger11.R.color.credit_red))
                binding.tvTransactionType.text = context.getString(com.example.nammasantheledger11.R.string.gave)
                binding.tvTransactionType.setTextColor(context.getColor(com.example.nammasantheledger11.R.color.credit_red))
            } else {
                binding.tvTransactionAmount.setTextColor(context.getColor(com.example.nammasantheledger11.R.color.payment_green))
                binding.tvTransactionType.text = context.getString(com.example.nammasantheledger11.R.string.got)
                binding.tvTransactionType.setTextColor(context.getColor(com.example.nammasantheledger11.R.color.payment_green))
            }
        }
    }

    class TransactionDiffCallback : DiffUtil.ItemCallback<Transaction>() {
        override fun areItemsTheSame(oldItem: Transaction, newItem: Transaction): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: Transaction, newItem: Transaction): Boolean =
            oldItem == newItem
    }
}
