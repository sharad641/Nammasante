package com.example.ledger.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.ledger.data.model.Transaction

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions WHERE customerId = :customerId ORDER BY timestamp DESC")
    fun getTransactionsForCustomer(customerId: Long): LiveData<List<Transaction>>

    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): LiveData<List<Transaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: Transaction)

    @Query("SELECT SUM(amount) FROM transactions WHERE type = 'Credit' AND customerId = :customerId")
    fun getTotalCreditForCustomer(customerId: Long): LiveData<Double>

    @Query("SELECT SUM(amount) FROM transactions WHERE type = 'Payment' AND customerId = :customerId")
    fun getTotalPaymentForCustomer(customerId: Long): LiveData<Double>

    @Query("SELECT SUM(amount) FROM transactions WHERE type = 'Credit'")
    fun getTotalCreditAll(): LiveData<Double>

    @Query("SELECT SUM(amount) FROM transactions WHERE type = 'Payment'")
    fun getTotalPaymentAll(): LiveData<Double>
}
