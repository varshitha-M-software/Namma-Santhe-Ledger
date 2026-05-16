package com.nammasanthe.ledger.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.switchMap
import com.nammasanthe.ledger.LedgerApplication
import com.nammasanthe.ledger.data.entity.CustomerWithBalance

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = (application as LedgerApplication).repository

    private val _searchQuery = MutableLiveData<String>("")
    val searchQuery: LiveData<String> = _searchQuery

    val customersWithBalance: LiveData<List<CustomerWithBalance>> =
        _searchQuery.switchMap { query ->
            if (query.isNullOrBlank()) {
                repository.allCustomersWithBalance
            } else {
                repository.searchCustomersWithBalance(query)
            }
        }

    val totalOutstanding: LiveData<Double> = repository.totalOutstanding
    val todaySales: LiveData<Double> = repository.todaySales
    val todayPayments: LiveData<Double> = repository.todayPayments

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }
}
