package com.nammasanthe.ledger.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.nammasanthe.ledger.data.entity.Customer
import com.nammasanthe.ledger.databinding.ItemCustomerSelectBinding

class CustomerSelectAdapter(
    private val onCustomerClick: (Customer) -> Unit
) : ListAdapter<Customer, CustomerSelectAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCustomerSelectBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(
        private val binding: ItemCustomerSelectBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(customer: Customer) {
            binding.tvCustomerName.text = customer.name
            binding.tvCustomerPhone.text = customer.phone.ifEmpty { "No phone" }
            binding.tvAvatar.text = customer.name.firstOrNull()?.uppercase() ?: "?"
            binding.root.setOnClickListener { onCustomerClick(customer) }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Customer>() {
        override fun areItemsTheSame(a: Customer, b: Customer) = a.id == b.id
        override fun areContentsTheSame(a: Customer, b: Customer) = a == b
    }
}
