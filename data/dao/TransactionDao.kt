package com.nammasanthe.ledger.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.nammasanthe.ledger.data.entity.Transaction

@Dao
interface TransactionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: Transaction): Long

    @Query("SELECT * FROM transactions WHERE customerId = :customerId ORDER BY timestamp DESC")
    fun getTransactionsForCustomer(customerId: Long): LiveData<List<Transaction>>

    @Query("""
        SELECT COALESCE(SUM(amount), 0) FROM transactions
        WHERE type = 'CREDIT'
        AND timestamp >= :startOfDay AND timestamp < :endOfDay
    """)
    fun getTodaySales(startOfDay: Long, endOfDay: Long): LiveData<Double>

    @Query("""
        SELECT COALESCE(
            SUM(CASE WHEN type = 'CREDIT' THEN amount ELSE 0 END) -
            SUM(CASE WHEN type = 'PAYMENT' THEN amount ELSE 0 END), 0
        ) FROM transactions
    """)
    fun getTotalOutstanding(): LiveData<Double>

    @Query("""
        SELECT COALESCE(SUM(amount), 0) FROM transactions
        WHERE type = 'PAYMENT'
        AND timestamp >= :startOfDay AND timestamp < :endOfDay
    """)
    fun getTodayPayments(startOfDay: Long, endOfDay: Long): LiveData<Double>

    @Query("SELECT * FROM transactions ORDER BY timestamp DESC LIMIT 50")
    fun getRecentTransactions(): LiveData<List<Transaction>>
}
