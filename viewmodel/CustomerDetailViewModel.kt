package com.nammasanthe.ledger.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.switchMap
import com.nammasanthe.ledger.LedgerApplication
import com.nammasanthe.ledger.data.entity.Customer
import com.nammasanthe.ledger.data.entity.Transaction

class CustomerDetailViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as LedgerApplication).repository

    private val _customerId = MutableLiveData<Long>()

    val customer: LiveData<Customer> = _customerId.switchMap { id ->
        repository.getCustomerById(id)
    }

    val transactions: LiveData<List<Transaction>> = _customerId.switchMap { id ->
        repository.getTransactionsForCustomer(id)
    }

    val balance: LiveData<Double> = _customerId.switchMap { id ->
        repository.getCustomerBalance(id)
    }

    fun loadCustomer(customerId: Long) {
        _customerId.value = customerId
    }
}
