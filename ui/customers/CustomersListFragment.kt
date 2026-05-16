package com.nammasanthe.ledger.ui.customers

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.nammasanthe.ledger.R
import com.nammasanthe.ledger.databinding.FragmentCustomersListBinding
import com.nammasanthe.ledger.ui.adapters.CustomerAdapter
import com.nammasanthe.ledger.viewmodel.HomeViewModel

class CustomersListFragment : Fragment() {

    private var _binding: FragmentCustomersListBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HomeViewModel by activityViewModels()
    private lateinit var customerAdapter: CustomerAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCustomersListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupSearch()
        observeData()
    }

    private fun setupRecyclerView() {
        customerAdapter = CustomerAdapter { customer ->
            val bundle = Bundle().apply {
                putLong("customerId", customer.id)
            }
            findNavController().navigate(R.id.action_customers_to_customerDetail, bundle)
        }
        binding.rvCustomers.apply {
            adapter = customerAdapter
            layoutManager = LinearLayoutManager(requireContext())
        }
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener { text ->
            viewModel.setSearchQuery(text?.toString() ?: "")
        }
    }

    private fun observeData() {
        viewModel.customersWithBalance.observe(viewLifecycleOwner) { customers ->
            customerAdapter.submitList(customers)
            binding.tvEmptyState.visibility =
                if (customers.isNullOrEmpty()) View.VISIBLE else View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
