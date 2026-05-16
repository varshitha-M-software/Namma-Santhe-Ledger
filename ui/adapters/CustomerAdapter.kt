package com.nammasanthe.ledger.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.nammasanthe.ledger.R
import com.nammasanthe.ledger.data.entity.CustomerWithBalance
import com.nammasanthe.ledger.databinding.ItemCustomerBinding

class CustomerAdapter(
    private val onCustomerClick: (CustomerWithBalance) -> Unit
) : ListAdapter<CustomerWithBalance, CustomerAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCustomerBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(
        private val binding: ItemCustomerBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(customer: CustomerWithBalance) {
            binding.tvCustomerName.text = customer.name
            binding.tvCustomerPhone.text = customer.phone.ifEmpty { "No phone" }
            binding.tvAvatar.text = customer.name.firstOrNull()?.uppercase() ?: "?"

            val balance = customer.balance
            binding.tvBalance.text = String.format("₹%.0f", kotlin.math.abs(balance))

            val color = if (balance > 0) {
                ContextCompat.getColor(binding.root.context, R.color.credit_red)
            } else {
                ContextCompat.getColor(binding.root.context, R.color.payment_green)
            }
            binding.tvBalance.setTextColor(color)

            binding.root.setOnClickListener { onCustomerClick(customer) }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<CustomerWithBalance>() {
        override fun areItemsTheSame(a: CustomerWithBalance, b: CustomerWithBalance) = a.id == b.id
        override fun areContentsTheSame(a: CustomerWithBalance, b: CustomerWithBalance) = a == b
    }
}
