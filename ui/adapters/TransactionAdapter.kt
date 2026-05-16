package com.nammasanthe.ledger.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.nammasanthe.ledger.R
import com.nammasanthe.ledger.data.entity.Transaction
import com.nammasanthe.ledger.databinding.ItemTransactionBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TransactionAdapter :
    ListAdapter<Transaction, TransactionAdapter.ViewHolder>(DiffCallback()) {

    private val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemTransactionBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(
        private val binding: ItemTransactionBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(transaction: Transaction) {
            val isCredit = transaction.type == "CREDIT"
            val context = binding.root.context

            binding.tvTransactionType.text = if (isCredit) "Credit (Udari)" else "Payment"
            binding.tvTransactionDate.text = dateFormat.format(Date(transaction.timestamp))

            val color = if (isCredit) {
                ContextCompat.getColor(context, R.color.credit_red)
            } else {
                ContextCompat.getColor(context, R.color.payment_green)
            }

            val prefix = if (isCredit) "- ₹" else "+ ₹"
            binding.tvTransactionAmount.text = String.format("%s%.0f", prefix, transaction.amount)
            binding.tvTransactionAmount.setTextColor(color)
            binding.viewTypeIndicator.setBackgroundColor(color)

            if (transaction.note.isNotEmpty()) {
                binding.tvTransactionNote.text = transaction.note
                binding.tvTransactionNote.visibility = View.VISIBLE
            } else {
                binding.tvTransactionNote.visibility = View.GONE
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Transaction>() {
        override fun areItemsTheSame(a: Transaction, b: Transaction) = a.id == b.id
        override fun areContentsTheSame(a: Transaction, b: Transaction) = a == b
    }
}
