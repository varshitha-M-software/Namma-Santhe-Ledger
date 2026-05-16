package com.nammasanthe.ledger.data.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.nammasanthe.ledger.data.entity.Customer
import com.nammasanthe.ledger.data.entity.CustomerWithBalance

@Dao
interface CustomerDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomer(customer: Customer): Long

    @Query("SELECT * FROM customers ORDER BY name ASC")
    fun getAllCustomers(): LiveData<List<Customer>>

    @Query("SELECT * FROM customers WHERE name LIKE '%' || :query || '%' ORDER BY name ASC")
    fun searchCustomers(query: String): LiveData<List<Customer>>

    @Query("""
        SELECT c.id, c.name, c.phone,
            COALESCE(
                (SELECT SUM(CASE WHEN t.type = 'CREDIT' THEN t.amount ELSE 0 END) -
                        SUM(CASE WHEN t.type = 'PAYMENT' THEN t.amount ELSE 0 END)
                 FROM transactions t WHERE t.customerId = c.id), 0
            ) AS balance
        FROM customers c
        ORDER BY c.name ASC
    """)
    fun getAllCustomersWithBalance(): LiveData<List<CustomerWithBalance>>

    @Query("""
        SELECT c.id, c.name, c.phone,
            COALESCE(
                (SELECT SUM(CASE WHEN t.type = 'CREDIT' THEN t.amount ELSE 0 END) -
                        SUM(CASE WHEN t.type = 'PAYMENT' THEN t.amount ELSE 0 END)
                 FROM transactions t WHERE t.customerId = c.id), 0
            ) AS balance
        FROM customers c
        WHERE c.name LIKE '%' || :query || '%'
        ORDER BY c.name ASC
    """)
    fun searchCustomersWithBalance(query: String): LiveData<List<CustomerWithBalance>>

    @Query("SELECT * FROM customers WHERE id = :id")
    fun getCustomerById(id: Long): LiveData<Customer>

    @Query("""
        SELECT COALESCE(
            SUM(CASE WHEN type = 'CREDIT' THEN amount ELSE 0 END) -
            SUM(CASE WHEN type = 'PAYMENT' THEN amount ELSE 0 END), 0
        ) FROM transactions WHERE customerId = :customerId
    """)
    fun getCustomerBalance(customerId: Long): LiveData<Double>
}
