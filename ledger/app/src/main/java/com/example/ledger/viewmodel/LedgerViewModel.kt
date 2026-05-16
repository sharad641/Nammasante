package com.example.ledger.viewmodel

import android.app.Application
import androidx.lifecycle.*
import com.example.ledger.data.AppDatabase
import com.example.ledger.data.model.Customer
import com.example.ledger.data.model.Transaction
import com.example.ledger.data.repository.LedgerRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class LedgerViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: LedgerRepository
    val allCustomers: LiveData<List<Customer>>
    val totalCreditAll: LiveData<Double>
    val totalPaymentAll: LiveData<Double>

    init {
        val database = AppDatabase.getDatabase(application)
        repository = LedgerRepository(database.customerDao(), database.transactionDao())
        allCustomers = repository.allCustomers
        totalCreditAll = repository.totalCreditAll
        totalPaymentAll = repository.totalPaymentAll
    }

    fun insertCustomer(customer: Customer) = viewModelScope.launch(Dispatchers.IO) {
        repository.insertCustomer(customer)
    }

    fun updateCustomer(customer: Customer) = viewModelScope.launch(Dispatchers.IO) {
        repository.updateCustomer(customer)
    }

    fun insertTransaction(transaction: Transaction) = viewModelScope.launch(Dispatchers.IO) {
        repository.insertTransaction(transaction)
    }

    fun getTransactionsForCustomer(customerId: Long): LiveData<List<Transaction>> {
        return repository.getTransactionsForCustomer(customerId)
    }

    fun getCustomerById(customerId: Long): LiveData<Customer> {
        return repository.getCustomerById(customerId)
    }

    fun searchCustomers(query: String): LiveData<List<Customer>> {
        return repository.searchCustomers(query)
    }

    fun getTotalCreditForCustomer(customerId: Long): LiveData<Double> {
        return repository.getTotalCreditForCustomer(customerId)
    }

    fun getTotalPaymentForCustomer(customerId: Long): LiveData<Double> {
        return repository.getTotalPaymentForCustomer(customerId)
    }
}
