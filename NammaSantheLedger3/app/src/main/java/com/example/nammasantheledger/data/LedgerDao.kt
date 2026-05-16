package com.example.nammasantheledger.data

import androidx.lifecycle.LiveData
import androidx.room.*

@Dao
interface LedgerDao {
    // Customer Operations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomer(customer: Customer): Long

    @Update
    suspend fun updateCustomer(customer: Customer)

    @Delete
    suspend fun deleteCustomer(customer: Customer)

    @Query("SELECT * FROM customers ORDER BY name ASC")
    fun getAllCustomers(): LiveData<List<Customer>>

    @Query("""
        SELECT c.*, 
        (SELECT IFNULL(SUM(amount), 0) FROM transactions WHERE customerId = c.id AND type IN ('Credit', 'Milk Entry')) - 
        (SELECT IFNULL(SUM(amount), 0) FROM transactions WHERE customerId = c.id AND type = 'Payment') as balance
        FROM customers c 
        ORDER BY name ASC
    """)
    fun getAllCustomersWithBalance(): LiveData<List<Customer>>

    @Query("SELECT * FROM customers WHERE name LIKE '%' || :searchQuery || '%' OR mobile LIKE '%' || :searchQuery || '%'")
    fun searchCustomers(searchQuery: String): LiveData<List<Customer>>

    @Query("SELECT * FROM customers WHERE id = :customerId")
    suspend fun getCustomerById(customerId: Long): Customer?

    // Transaction Operations
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: Transaction)

    @Update
    suspend fun updateTransaction(transaction: Transaction)

    @Delete
    suspend fun deleteTransaction(transaction: Transaction)

    @Query("SELECT * FROM transactions WHERE customerId = :customerId ORDER BY date DESC")
    fun getTransactionsByCustomer(customerId: Long): LiveData<List<Transaction>>

    @Query("SELECT * FROM transactions ORDER BY date DESC")
    fun getAllTransactions(): LiveData<List<Transaction>>

    // Financial Summaries
    @Query("SELECT SUM(amount) FROM transactions WHERE type = 'Credit' AND customerId = :customerId")
    fun getTotalCreditForCustomer(customerId: Long): LiveData<Double>

    @Query("SELECT SUM(amount) FROM transactions WHERE type = 'Payment' AND customerId = :customerId")
    fun getTotalPaymentForCustomer(customerId: Long): LiveData<Double>

    @Query("SELECT SUM(amount) FROM transactions WHERE type = 'Credit'")
    fun getTotalCredit(): LiveData<Double>

    @Query("SELECT SUM(amount) FROM transactions WHERE type = 'Payment'")
    fun getTotalPayment(): LiveData<Double>

    @Query("SELECT SUM(amount) FROM transactions WHERE date >= :startOfDay AND type = 'Credit'")
    fun getTodayCredit(startOfDay: Long): LiveData<Double>

    @Query("SELECT SUM(amount) FROM transactions WHERE date >= :startOfDay AND type = 'Payment'")
    fun getTodayPayment(startOfDay: Long): LiveData<Double>

    @Query("SELECT COUNT(*) FROM customers")
    fun getCustomerCount(): LiveData<Int>

    @Query("SELECT (SELECT IFNULL(SUM(amount), 0) FROM transactions WHERE customerId = customers.id AND type IN ('Credit', 'Milk Entry')) - (SELECT IFNULL(SUM(amount), 0) FROM transactions WHERE customerId = customers.id AND type = 'Payment') FROM customers WHERE id = :customerId")
    fun getCustomerBalance(customerId: Long): LiveData<Double>
}
