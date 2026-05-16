package com.example.nammasantheledger.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.nammasantheledger.R
import com.example.nammasantheledger.data.Transaction
import com.example.nammasantheledger.databinding.TransactionItemBinding
import java.text.SimpleDateFormat
import java.util.*

class TransactionAdapter(
    private val onLongClick: (Transaction) -> Unit
) : ListAdapter<Transaction, TransactionAdapter.TransactionViewHolder>(TransactionDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val binding = TransactionItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TransactionViewHolder(binding, onLongClick)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class TransactionViewHolder(
        private val binding: TransactionItemBinding,
        private val onLongClick: (Transaction) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        private val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())

        fun bind(transaction: Transaction) {
            binding.root.setOnLongClickListener {
                onLongClick(transaction)
                true
            }
            binding.tvTransactionDate.text = dateFormat.format(Date(transaction.date))
            
            val noteText = if (transaction.type == "Milk Entry" && transaction.quantity > 0) {
                "Qty: ${transaction.quantity}L | ${transaction.notes ?: ""}"
            } else {
                transaction.notes ?: ""
            }
            binding.tvTransactionNote.text = noteText.ifEmpty { transaction.type }
            
            val formattedAmount = String.format(java.util.Locale.getDefault(), "₹ %.2f", transaction.amount)

            when (transaction.type) {
                "Credit", "Milk Entry" -> {
                    binding.tvCreditAmount.visibility = android.view.View.VISIBLE
                    binding.tvPaymentAmount.visibility = android.view.View.GONE
                    binding.tvCreditAmount.text = formattedAmount
                    binding.tvTypeLabel.text = binding.root.context.getString(R.string.you_gave)
                    binding.tvTypeLabel.setTextColor(ContextCompat.getColor(binding.root.context, R.color.credit_red))
                }
                "Payment" -> {
                    binding.tvCreditAmount.visibility = android.view.View.GONE
                    binding.tvPaymentAmount.visibility = android.view.View.VISIBLE
                    binding.tvPaymentAmount.text = formattedAmount
                    binding.tvTypeLabel.text = binding.root.context.getString(R.string.you_got)
                    binding.tvTypeLabel.setTextColor(ContextCompat.getColor(binding.root.context, R.color.payment_green))
                }
                else -> {
                    binding.tvCreditAmount.visibility = android.view.View.GONE
                    binding.tvPaymentAmount.visibility = android.view.View.GONE
                    binding.tvTypeLabel.text = ""
                }
            }
        }
    }

    class TransactionDiffCallback : DiffUtil.ItemCallback<Transaction>() {
        override fun areItemsTheSame(oldItem: Transaction, newItem: Transaction): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Transaction, newItem: Transaction): Boolean {
            return oldItem == newItem
        }
    }
}
