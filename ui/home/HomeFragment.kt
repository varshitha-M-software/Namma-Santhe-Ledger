package com.nammasanthe.ledger.ui.home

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
import com.nammasanthe.ledger.databinding.FragmentHomeBinding
import com.nammasanthe.ledger.ui.adapters.CustomerAdapter
import com.nammasanthe.ledger.viewmodel.HomeViewModel

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HomeViewModel by activityViewModels()
    private lateinit var customerAdapter: CustomerAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupSearch()
        setupFab()
        observeData()
    }

    private fun setupRecyclerView() {
        customerAdapter = CustomerAdapter { customer ->
            val bundle = Bundle().apply {
                putLong("customerId", customer.id)
            }
            findNavController().navigate(R.id.action_home_to_customerDetail, bundle)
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

    private fun setupFab() {
        binding.fabAddTransaction.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_addTransaction)
        }
    }

    private fun observeData() {
        viewModel.totalOutstanding.observe(viewLifecycleOwner) { total ->
            binding.tvTotalOutstanding.text = String.format("₹%.0f", total ?: 0.0)
        }

        viewModel.todaySales.observe(viewLifecycleOwner) { sales ->
            binding.tvTodaySales.text = String.format("₹%.0f", sales ?: 0.0)
        }

        viewModel.todayPayments.observe(viewLifecycleOwner) { payments ->
            binding.tvTodayPayments.text = String.format("₹%.0f", payments ?: 0.0)
        }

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
