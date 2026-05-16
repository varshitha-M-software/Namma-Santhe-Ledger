package com.nammasanthe.ledger.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.nammasanthe.ledger.LedgerApplication
import com.nammasanthe.ledger.data.entity.Customer
import com.nammasanthe.ledger.data.entity.Transaction
import kotlinx.coroutines.launch

class AddTransactionViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as LedgerApplication).repository

    // Step tracking
    private val _currentStep = MutableLiveData(1)
    val currentStep: LiveData<Int> = _currentStep

    // Customer selection
    private val _selectedCustomer = MutableLiveData<Customer?>()
    val selectedCustomer: LiveData<Customer?> = _selectedCustomer

    // Customer search
    private val _customerSearchQuery = MutableLiveData("")
    val customerSearchResults: LiveData<List<Customer>> =
        _customerSearchQuery.switchMap { query ->
            if (query.isNullOrBlank()) {
                repository.allCustomers
            } else {
                repository.searchCustomers(query)
            }
        }

    // Transaction details
    private val _amount = MutableLiveData("")
    val amount: LiveData<String> = _amount

    private val _transactionType = MutableLiveData("CREDIT")
    val transactionType: LiveData<String> = _transactionType

    private val _note = MutableLiveData("")
    val note: LiveData<String> = _note

    // Save result
    private val _saveResult = MutableLiveData<Boolean?>()
    val saveResult: LiveData<Boolean?> = _saveResult

    fun searchCustomers(query: String) {
        _customerSearchQuery.value = query
    }

    fun selectCustomer(customer: Customer) {
        _selectedCustomer.value = customer
        _currentStep.value = 2
    }

    fun createAndSelectCustomer(name: String, phone: String) {
        viewModelScope.launch {
            val customer = Customer(name = name, phone = phone)
            val id = repository.insertCustomer(customer)
            _selectedCustomer.value = customer.copy(id = id)
            _currentStep.value = 2
        }
    }

    fun goBackToStep1() {
        _currentStep.value = 1
    }

    fun appendDigit(digit: String) {
        val current = _amount.value ?: ""
        if (digit == "." && current.contains(".")) return
        if (digit == "." && current.isEmpty()) {
            _amount.value = "0."
            return
        }
        _amount.value = current + digit
    }

    fun deleteLastDigit() {
        val current = _amount.value ?: ""
        if (current.isNotEmpty()) {
            _amount.value = current.dropLast(1)
        }
    }

    fun clearAmount() {
        _amount.value = ""
    }

    fun setTransactionType(type: String) {
        _transactionType.value = type
    }

    fun setNote(note: String) {
        _note.value = note
    }

    fun saveTransaction() {
        val customer = _selectedCustomer.value ?: return
        val amountStr = _amount.value ?: return
        val amountVal = amountStr.toDoubleOrNull() ?: return
        if (amountVal <= 0) return

        viewModelScope.launch {
            val transaction = Transaction(
                customerId = customer.id,
                amount = amountVal,
                type = _transactionType.value ?: "CREDIT",
                note = _note.value ?: "",
                timestamp = System.currentTimeMillis()
            )
            repository.insertTransaction(transaction)
            _saveResult.value = true
        }
    }

    fun resetSaveResult() {
        _saveResult.value = null
    }

    fun reset() {
        _currentStep.value = 1
        _selectedCustomer.value = null
        _amount.value = ""
        _transactionType.value = "CREDIT"
        _note.value = ""
        _saveResult.value = null
        _customerSearchQuery.value = ""
    }
}
