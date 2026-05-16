package com.example.nammasantheledger.viewmodel

import android.app.Application
import androidx.lifecycle.*
import com.example.nammasantheledger.data.AppDatabase
import com.example.nammasantheledger.data.Customer
import com.example.nammasantheledger.data.Transaction
import com.example.nammasantheledger.repository.LedgerRepository
import kotlinx.coroutines.launch
import java.util.*

class LedgerViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: LedgerRepository
    val allCustomers: LiveData<List<Customer>>
    val totalCredit: LiveData<Double>
    val totalPayment: LiveData<Double>
    val customerCount: LiveData<Int>

    init {
        val ledgerDao = AppDatabase.getDatabase(application).ledgerDao()
        repository = LedgerRepository(ledgerDao)
        allCustomers = repository.allCustomers
        totalCredit = repository.totalCredit
        totalPayment = repository.totalPayment
        customerCount = ledgerDao.getCustomerCount()
    }

    fun getTodayCredit(): LiveData<Double> {
        return repository.getTodayCredit(getStartOfDay())
    }

    fun getTodayPayment(): LiveData<Double> {
        return repository.getTodayPayment(getStartOfDay())
    }

    private fun getStartOfDay(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    fun searchCustomers(query: String): LiveData<List<Customer>> {
        return repository.searchCustomers(query)
    }

    fun insertCustomer(customer: Customer) = viewModelScope.launch {
        repository.insertCustomer(customer)
    }

    fun updateCustomer(customer: Customer) = viewModelScope.launch {
        repository.updateCustomer(customer)
    }

    fun deleteCustomer(customer: Customer) = viewModelScope.launch {
        repository.deleteCustomer(customer)
    }

    fun insertTransaction(transaction: Transaction) = viewModelScope.launch {
        repository.insertTransaction(transaction)
    }

    fun deleteTransaction(transaction: Transaction) = viewModelScope.launch {
        repository.deleteTransaction(transaction)
    }

    fun getTransactionsByCustomer(customerId: Long): LiveData<List<Transaction>> {
        return repository.getTransactionsByCustomer(customerId)
    }

    fun getTotalCreditForCustomer(customerId: Long): LiveData<Double> {
        return repository.getTotalCreditForCustomer(customerId)
    }

    fun getTotalPaymentForCustomer(customerId: Long): LiveData<Double> {
        return repository.getTotalPaymentForCustomer(customerId)
    }

    suspend fun getCustomerById(customerId: Long): Customer? {
        return repository.getCustomerById(customerId)
    }
}
