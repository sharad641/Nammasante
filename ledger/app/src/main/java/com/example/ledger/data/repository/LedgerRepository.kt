package com.example.ledger.data.repository

import androidx.lifecycle.LiveData
import com.example.ledger.data.dao.CustomerDao
import com.example.ledger.data.dao.TransactionDao
import com.example.ledger.data.model.Customer
import com.example.ledger.data.model.Transaction

class LedgerRepository(private val customerDao: CustomerDao, private val transactionDao: TransactionDao) {

    val allCustomers: LiveData<List<Customer>> = customerDao.getAllCustomers()
    val allTransactions: LiveData<List<Transaction>> = transactionDao.getAllTransactions()
    val totalCreditAll: LiveData<Double> = transactionDao.getTotalCreditAll()
    val totalPaymentAll: LiveData<Double> = transactionDao.getTotalPaymentAll()

    suspend fun insertCustomer(customer: Customer): Long {
        return customerDao.insertCustomer(customer)
    }

    suspend fun updateCustomer(customer: Customer) {
        customerDao.updateCustomer(customer)
    }

    suspend fun insertTransaction(transaction: Transaction) {
        transactionDao.insertTransaction(transaction)
    }

    fun getTransactionsForCustomer(customerId: Long): LiveData<List<Transaction>> {
        return transactionDao.getTransactionsForCustomer(customerId)
    }

    fun getCustomerById(customerId: Long): LiveData<Customer> {
        return customerDao.getCustomerById(customerId)
    }

    fun searchCustomers(query: String): LiveData<List<Customer>> {
        return customerDao.searchCustomers(query)
    }

    fun getTotalCreditForCustomer(customerId: Long): LiveData<Double> {
        return transactionDao.getTotalCreditForCustomer(customerId)
    }

    fun getTotalPaymentForCustomer(customerId: Long): LiveData<Double> {
        return transactionDao.getTotalPaymentForCustomer(customerId)
    }
}
