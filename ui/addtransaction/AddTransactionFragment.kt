package com.nammasanthe.ledger.ui.addtransaction

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.nammasanthe.ledger.R
import com.nammasanthe.ledger.databinding.FragmentAddTransactionBinding
import com.nammasanthe.ledger.ui.adapters.CustomerSelectAdapter
import com.nammasanthe.ledger.viewmodel.AddTransactionViewModel

class AddTransactionFragment : Fragment() {

    private var _binding: FragmentAddTransactionBinding? = null
    private val binding get() = _binding!!
    private val viewModel: AddTransactionViewModel by viewModels()
    private lateinit var customerSelectAdapter: CustomerSelectAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAddTransactionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.reset()
        setupToolbar()
        setupStep1()
        setupStep2()
        observeData()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun setupStep1() {
        customerSelectAdapter = CustomerSelectAdapter { customer ->
            viewModel.selectCustomer(customer)
        }

        binding.rvCustomerSelect.apply {
            adapter = customerSelectAdapter
            layoutManager = LinearLayoutManager(requireContext())
        }

        binding.etCustomerSearch.addTextChangedListener { text ->
            val query = text?.toString() ?: ""
            viewModel.searchCustomers(query)
            binding.cardAddNewCustomer.visibility =
                if (query.isNotEmpty()) View.VISIBLE else View.GONE
            binding.etNewCustomerName.setText(query)
        }

        binding.btnCreateCustomer.setOnClickListener {
            val name = binding.etNewCustomerName.text?.toString()?.trim() ?: ""
            val phone = binding.etNewCustomerPhone.text?.toString()?.trim() ?: ""
            if (name.isNotEmpty()) {
                viewModel.createAndSelectCustomer(name, phone)
            }
        }
    }

    private fun setupStep2() {
        // Numeric keypad
        val digitButtons = listOf(
            binding.btn0, binding.btn1, binding.btn2, binding.btn3,
            binding.btn4, binding.btn5, binding.btn6, binding.btn7,
            binding.btn8, binding.btn9, binding.btnDot
        )
        digitButtons.forEach { btn ->
            btn.setOnClickListener { viewModel.appendDigit(btn.text.toString()) }
        }
        binding.btnDelete.setOnClickListener { viewModel.deleteLastDigit() }

        // Transaction type toggle
        binding.toggleTransactionType.check(R.id.btnCredit)
        binding.btnCredit.setOnClickListener { viewModel.setTransactionType("CREDIT") }
        binding.btnPayment.setOnClickListener { viewModel.setTransactionType("PAYMENT") }

        // Change customer
        binding.btnChangeCustomer.setOnClickListener { viewModel.goBackToStep1() }

        // Save
        binding.btnSave.setOnClickListener {
            val note = binding.etNote.text?.toString() ?: ""
            viewModel.setNote(note)
            viewModel.saveTransaction()
        }
    }

    private fun observeData() {
        viewModel.currentStep.observe(viewLifecycleOwner) { step ->
            if (step == 1) {
                binding.layoutStep1.visibility = View.VISIBLE
                binding.layoutStep2.visibility = View.GONE
                binding.tvStep1.setBackgroundResource(R.drawable.bg_step_active)
                binding.tvStep1.setTextColor(resources.getColor(R.color.primary, null))
                binding.tvStep2.setBackgroundResource(R.drawable.bg_step_inactive)
                binding.tvStep2.setTextColor(resources.getColor(R.color.text_secondary, null))
            } else {
                binding.layoutStep1.visibility = View.GONE
                binding.layoutStep2.visibility = View.VISIBLE
                binding.tvStep1.setBackgroundResource(R.drawable.bg_step_inactive)
                binding.tvStep1.setTextColor(resources.getColor(R.color.text_secondary, null))
                binding.tvStep2.setBackgroundResource(R.drawable.bg_step_active)
                binding.tvStep2.setTextColor(resources.getColor(R.color.primary, null))
            }
        }

        viewModel.customerSearchResults.observe(viewLifecycleOwner) { customers ->
            customerSelectAdapter.submitList(customers)
        }

        viewModel.selectedCustomer.observe(viewLifecycleOwner) { customer ->
            customer?.let {
                binding.tvSelectedCustomer.text = it.name
            }
        }

        viewModel.amount.observe(viewLifecycleOwner) { amount ->
            binding.tvAmountDisplay.text = if (amount.isNullOrEmpty()) "₹0" else "₹$amount"
        }

        viewModel.saveResult.observe(viewLifecycleOwner) { result ->
            if (result == true) {
                Toast.makeText(requireContext(), R.string.transaction_saved, Toast.LENGTH_SHORT).show()
                viewModel.resetSaveResult()
                findNavController().navigateUp()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
