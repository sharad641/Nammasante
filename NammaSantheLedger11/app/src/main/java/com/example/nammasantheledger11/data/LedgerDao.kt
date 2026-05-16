package com.example.nammasantheledger11.data

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface LedgerDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomer(customer: Customer): Long

    @Query("SELECT c.*, (SELECT SUM(CASE WHEN t.type = 'CREDIT' THEN t.amount ELSE -t.amount END) FROM transactions t WHERE t.customerId = c.id) as balance FROM customers c ORDER BY c.name ASC")
    fun getAllCustomersWithBalance(): LiveData<List<CustomerWithBalance>>

    @Query("SELECT c.*, (SELECT SUM(CASE WHEN t.type = 'CREDIT' THEN t.amount ELSE -t.amount END) FROM transactions t WHERE t.customerId = c.id) as balance FROM customers c WHERE c.name LIKE :query ORDER BY c.name ASC")
    fun searchCustomersWithBalance(query: String): LiveData<List<CustomerWithBalance>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: Transaction): Long

    @Query("SELECT * FROM transactions WHERE customerId = :customerId ORDER BY date DESC")
    fun getTransactionsByCustomer(customerId: Int): LiveData<List<Transaction>>

    @Query("SELECT SUM(CASE WHEN type = 'CREDIT' THEN amount ELSE -amount END) FROM transactions")
    fun getTotalOutstanding(): LiveData<Double?>

    @Query("SELECT SUM(amount) FROM transactions WHERE type = 'CREDIT' AND date >= :startOfDay")
    fun getTodaySales(startOfDay: Long): LiveData<Double?>

    @Query("SELECT SUM(CASE WHEN type = 'CREDIT' THEN amount ELSE -amount END) FROM transactions WHERE customerId = :customerId")
    fun getCustomerBalance(customerId: Int): LiveData<Double?>
    
    @Query("SELECT COUNT(*) FROM customers")
    fun getCustomerCount(): LiveData<Int>

    @Query("SELECT c.*, (SELECT SUM(CASE WHEN t.type = 'CREDIT' THEN t.amount ELSE -t.amount END) FROM transactions t WHERE t.customerId = c.id) as balance FROM customers c ORDER BY c.name ASC")
    suspend fun getAllCustomersWithBalanceList(): List<CustomerWithBalance>

    @Query("SELECT SUM(amount) FROM transactions WHERE type = 'CREDIT' AND date >= :startOfDay AND (category IS NULL OR category != 'MILK')")
    fun getTodayCredit(startOfDay: Long): LiveData<Double?>

    @Query("SELECT SUM(amount) FROM transactions WHERE type = 'PAYMENT' AND date >= :startOfDay")
    fun getTodayPayment(startOfDay: Long): LiveData<Double?>

    // Milk Entry Queries
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMilkEntry(entry: MilkEntry): Long

    @Query("SELECT SUM(totalAmount) FROM milk_entries WHERE date >= :startOfDay")
    fun getTodayMilkSales(startOfDay: Long): LiveData<Double?>

    @Query("SELECT SUM(CASE WHEN type = 'CREDIT' THEN amount ELSE -amount END) FROM transactions WHERE customerId = :customerId AND category = 'MILK'")
    fun getCustomerMilkBalance(customerId: Int): LiveData<Double?>

    @Query("SELECT SUM(CASE WHEN type = 'CREDIT' THEN amount ELSE -amount END) FROM transactions WHERE customerId = :customerId AND (category IS NULL OR category != 'MILK')")
    fun getCustomerGeneralBalance(customerId: Int): LiveData<Double?>

    @Query("SELECT * FROM milk_entries WHERE customerId = :customerId ORDER BY date DESC")
    fun getMilkEntriesByCustomer(customerId: Int): LiveData<List<MilkEntry>>

    @Query("SELECT * FROM milk_entries WHERE date >= :startOfDay AND date <= :endOfDay")
    fun getMilkEntriesByDateRange(startOfDay: Long, endOfDay: Long): LiveData<List<MilkEntry>>

    @Query("SELECT * FROM customers WHERE isSubscriptionActive = 1 ORDER BY name ASC")
    fun getSubscriptionCustomers(): LiveData<List<Customer>>
}
