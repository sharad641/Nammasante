package com.example.nammasantheledger11.repository

import androidx.lifecycle.LiveData
import com.example.nammasantheledger11.data.Customer
import com.example.nammasantheledger11.data.CustomerWithBalance
import com.example.nammasantheledger11.data.LedgerDao
import com.example.nammasantheledger11.data.Transaction
import java.util.Calendar

class LedgerRepository(private val ledgerDao: LedgerDao) {

    val allCustomersWithBalance: LiveData<List<CustomerWithBalance>> = ledgerDao.getAllCustomersWithBalance()
    val totalOutstanding: LiveData<Double?> = ledgerDao.getTotalOutstanding()
    val customerCount: LiveData<Int> = ledgerDao.getCustomerCount()

    fun getTodaySales(): LiveData<Double?> {
        return ledgerDao.getTodayMilkSales(getStartOfDay())
    }

    fun getTodayCredit(): LiveData<Double?> {
        return ledgerDao.getTodayCredit(getStartOfDay())
    }

    fun getTodayPayment(): LiveData<Double?> {
        return ledgerDao.getTodayPayment(getStartOfDay())
    }

    fun searchCustomers(query: String): LiveData<List<CustomerWithBalance>> {
        return ledgerDao.searchCustomersWithBalance("%$query%")
    }

    suspend fun insertCustomer(customer: Customer): Long {
        return ledgerDao.insertCustomer(customer)
    }

    suspend fun insertTransaction(transaction: Transaction): Long {
        return ledgerDao.insertTransaction(transaction)
    }

    fun getTransactionsByCustomer(customerId: Int): LiveData<List<Transaction>> {
        return ledgerDao.getTransactionsByCustomer(customerId)
    }

    fun getCustomerBalance(customerId: Int): LiveData<Double?> {
        return ledgerDao.getCustomerBalance(customerId)
    }

    fun getCustomerMilkBalance(customerId: Int): LiveData<Double?> {
        return ledgerDao.getCustomerMilkBalance(customerId)
    }

    fun getCustomerGeneralBalance(customerId: Int): LiveData<Double?> {
        return ledgerDao.getCustomerGeneralBalance(customerId)
    }

    suspend fun getAllCustomersWithBalanceList(): List<CustomerWithBalance> {
        return ledgerDao.getAllCustomersWithBalanceList()
    }

    // Milk Entry Methods
    suspend fun insertMilkEntry(entry: com.example.nammasantheledger11.data.MilkEntry) {
        ledgerDao.insertMilkEntry(entry)
    }

    fun getMilkEntriesByCustomer(customerId: Int) = ledgerDao.getMilkEntriesByCustomer(customerId)

    fun getMilkEntriesForToday(): LiveData<List<com.example.nammasantheledger11.data.MilkEntry>> {
        val start = getStartOfDay()
        val end = getEndOfDay()
        return ledgerDao.getMilkEntriesByDateRange(start, end)
    }

    private fun getStartOfDay(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    private fun getEndOfDay(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        return calendar.timeInMillis
    }
}
