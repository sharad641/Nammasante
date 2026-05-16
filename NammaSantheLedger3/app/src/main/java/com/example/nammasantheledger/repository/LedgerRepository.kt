package com.example.nammasantheledger.repository

import androidx.lifecycle.LiveData
import com.example.nammasantheledger.data.Customer
import com.example.nammasantheledger.data.LedgerDao
import com.example.nammasantheledger.data.Transaction

class LedgerRepository(private val ledgerDao: LedgerDao) {

    val allCustomers: LiveData<List<Customer>> = ledgerDao.getAllCustomersWithBalance()
    val allTransactions: LiveData<List<Transaction>> = ledgerDao.getAllTransactions()
    val totalCredit: LiveData<Double> = ledgerDao.getTotalCredit()
    val totalPayment: LiveData<Double> = ledgerDao.getTotalPayment()

    fun searchCustomers(query: String): LiveData<List<Customer>> {
        return ledgerDao.searchCustomers(query)
    }

    suspend fun insertCustomer(customer: Customer): Long {
        return ledgerDao.insertCustomer(customer)
    }

    suspend fun updateCustomer(customer: Customer) {
        ledgerDao.updateCustomer(customer)
    }

    suspend fun deleteCustomer(customer: Customer) {
        ledgerDao.deleteCustomer(customer)
    }

    suspend fun getCustomerById(customerId: Long): Customer? {
        return ledgerDao.getCustomerById(customerId)
    }

    suspend fun insertTransaction(transaction: Transaction) {
        ledgerDao.insertTransaction(transaction)
    }

    suspend fun deleteTransaction(transaction: Transaction) {
        ledgerDao.deleteTransaction(transaction)
    }

    fun getTransactionsByCustomer(customerId: Long): LiveData<List<Transaction>> {
        return ledgerDao.getTransactionsByCustomer(customerId)
    }

    fun getTotalCreditForCustomer(customerId: Long): LiveData<Double> {
        return ledgerDao.getTotalCreditForCustomer(customerId)
    }

    fun getTotalPaymentForCustomer(customerId: Long): LiveData<Double> {
        return ledgerDao.getTotalPaymentForCustomer(customerId)
    }

    fun getTodayCredit(startOfDay: Long): LiveData<Double> {
        return ledgerDao.getTodayCredit(startOfDay)
    }

    fun getTodayPayment(startOfDay: Long): LiveData<Double> {
        return ledgerDao.getTodayPayment(startOfDay)
    }
}
