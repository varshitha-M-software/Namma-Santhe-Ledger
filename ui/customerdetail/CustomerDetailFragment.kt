package com.nammasanthe.ledger.ui.customerdetail

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.nammasanthe.ledger.R
import com.nammasanthe.ledger.databinding.FragmentCustomerDetailBinding
import com.nammasanthe.ledger.ui.adapters.TransactionAdapter
import com.nammasanthe.ledger.viewmodel.CustomerDetailViewModel

class CustomerDetailFragment : Fragment() {

    private var _binding: FragmentCustomerDetailBinding? = null
    private val binding get() = _binding!!
    private val viewModel: CustomerDetailViewModel by viewModels()
    private lateinit var transactionAdapter: TransactionAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCustomerDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val customerId = arguments?.getLong("customerId") ?: return
        viewModel.loadCustomer(customerId)

        setupToolbar()
        setupRecyclerView()
        setupWhatsApp()
        observeData()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun setupRecyclerView() {
        transactionAdapter = TransactionAdapter()
        binding.rvTransactions.apply {
            adapter = transactionAdapter
            layoutManager = LinearLayoutManager(requireContext())
        }
    }

    private fun setupWhatsApp() {
        binding.btnWhatsApp.setOnClickListener {
            val customer = viewModel.customer.value ?: return@setOnClickListener
            val balance = viewModel.balance.value ?: 0.0
            val message = "Namaste ${customer.name}, your pending due is ₹${String.format("%.0f", balance)}. " +
                    "Please pay at your convenience. - Namma Santhe"

            val phone = customer.phone.replace(Regex("[^0-9+]"), "")
            val uri = if (phone.isNotEmpty()) {
                Uri.parse("https://api.whatsapp.com/send?phone=$phone&text=${Uri.encode(message)}")
            } else {
                Uri.parse("https://api.whatsapp.com/send?text=${Uri.encode(message)}")
            }

            val intent = Intent(Intent.ACTION_VIEW, uri)
            startActivity(intent)
        }
    }

    private fun observeData() {
        viewModel.customer.observe(viewLifecycleOwner) { customer ->
            customer?.let {
                binding.tvCustomerName.text = it.name
                binding.tvCustomerPhone.text = it.phone.ifEmpty { "No phone number" }
            }
        }

        viewModel.balance.observe(viewLifecycleOwner) { balance ->
            val amount = balance ?: 0.0
            binding.tvBalance.text = String.format("₹%.0f", kotlin.math.abs(amount))
            val color = if (amount > 0) {
                ContextCompat.getColor(requireContext(), R.color.credit_red)
            } else {
                ContextCompat.getColor(requireContext(), R.color.payment_green)
            }
            binding.tvBalance.setTextColor(color)
        }

        viewModel.transactions.observe(viewLifecycleOwner) { transactions ->
            transactionAdapter.submitList(transactions)
            binding.tvEmptyTransactions.visibility =
                if (transactions.isNullOrEmpty()) View.VISIBLE else View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
