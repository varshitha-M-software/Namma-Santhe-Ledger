package com.nammasanthe.ledger.data.repository

import androidx.lifecycle.LiveData
import com.nammasanthe.ledger.data.dao.CustomerDao
import com.nammasanthe.ledger.data.dao.TransactionDao
import com.nammasanthe.ledger.data.entity.Customer
import com.nammasanthe.ledger.data.entity.CustomerWithBalance
import com.nammasanthe.ledger.data.entity.Transaction
import java.util.Calendar

class LedgerRepository(
    private val customerDao: CustomerDao,
    private val transactionDao: TransactionDao
) {

    // ---- Customers ----

    val allCustomersWithBalance: LiveData<List<CustomerWithBalance>> =
        customerDao.getAllCustomersWithBalance()

    val allCustomers: LiveData<List<Customer>> = customerDao.getAllCustomers()

    fun searchCustomersWithBalance(query: String): LiveData<List<CustomerWithBalance>> =
        customerDao.searchCustomersWithBalance(query)

    fun searchCustomers(query: String): LiveData<List<Customer>> =
        customerDao.searchCustomers(query)

    fun getCustomerById(id: Long): LiveData<Customer> =
        customerDao.getCustomerById(id)

    fun getCustomerBalance(customerId: Long): LiveData<Double> =
        customerDao.getCustomerBalance(customerId)

    suspend fun insertCustomer(customer: Customer): Long =
        customerDao.insertCustomer(customer)

    // ---- Transactions ----

    fun getTransactionsForCustomer(customerId: Long): LiveData<List<Transaction>> =
        transactionDao.getTransactionsForCustomer(customerId)

    suspend fun insertTransaction(transaction: Transaction): Long =
        transactionDao.insertTransaction(transaction)

    // ---- Dashboard ----

    val totalOutstanding: LiveData<Double> = transactionDao.getTotalOutstanding()

    val todaySales: LiveData<Double> by lazy {
        val (start, end) = getTodayRange()
        transactionDao.getTodaySales(start, end)
    }

    val todayPayments: LiveData<Double> by lazy {
        val (start, end) = getTodayRange()
        transactionDao.getTodayPayments(start, end)
    }

    private fun getTodayRange(): Pair<Long, Long> {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startOfDay = calendar.timeInMillis
        calendar.add(Calendar.DAY_OF_MONTH, 1)
        val endOfDay = calendar.timeInMillis
        return Pair(startOfDay, endOfDay)
    }
}
