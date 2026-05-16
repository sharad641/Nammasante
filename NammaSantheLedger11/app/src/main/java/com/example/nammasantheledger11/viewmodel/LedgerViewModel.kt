package com.example.nammasantheledger11.viewmodel

import android.app.Application
import androidx.lifecycle.*
import com.example.nammasantheledger11.data.AppDatabase
import com.example.nammasantheledger11.data.Customer
import com.example.nammasantheledger11.data.CustomerWithBalance
import com.example.nammasantheledger11.data.Transaction
import com.example.nammasantheledger11.repository.FirebaseRepository
import com.example.nammasantheledger11.repository.LedgerRepository
import kotlinx.coroutines.launch

class LedgerViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: LedgerRepository
    private val firebaseRepository = FirebaseRepository()
    private val _searchQuery = MutableLiveData<String>("")
    private val _filterType = MutableLiveData<FilterType>(FilterType.ALL)

    val totalOutstanding: LiveData<Double?>
    val todayMilkSales: LiveData<Double?>
    val todayGave: LiveData<Double?>
    val todayGot: LiveData<Double?>
    val customerCount: LiveData<Int>
    val todaySummary: LiveData<SummaryData>

    enum class FilterType { ALL, PENDING, SETTLED }

    init {
        val ledgerDao = AppDatabase.getDatabase(application).ledgerDao()
        repository = LedgerRepository(ledgerDao)
        
        totalOutstanding = repository.totalOutstanding
        todayMilkSales = repository.getTodaySales()
        todayGave = repository.getTodayCredit()
        todayGot = repository.getTodayPayment()
        customerCount = repository.customerCount
        
        todaySummary = MediatorLiveData<SummaryData>().apply {
            addSource(todayGave) { credit ->
                value = SummaryData(credit ?: 0.0, todayGot.value ?: 0.0)
            }
            addSource(todayGot) { payment ->
                value = SummaryData(todayGave.value ?: 0.0, payment ?: 0.0)
            }
        }
    }

    val allCustomers: LiveData<List<CustomerWithBalance>> = MediatorLiveData<List<CustomerWithBalance>>().apply {
        var currentList: List<CustomerWithBalance> = emptyList()
        var currentQuery: String = ""
        var currentFilter: FilterType = FilterType.ALL

        fun update() {
            val filtered = currentList.filter {
                val matchesQuery = it.customer.name.contains(currentQuery, ignoreCase = true)
                val matchesFilter = when (currentFilter) {
                    FilterType.ALL -> true
                    FilterType.PENDING -> (it.balance ?: 0.0) > 0
                    FilterType.SETTLED -> (it.balance ?: 0.0) <= 0
                }
                matchesQuery && matchesFilter
            }
            value = filtered
        }

        addSource(_searchQuery.switchMap { query ->
            currentQuery = query ?: ""
            if (currentQuery.isEmpty()) repository.allCustomersWithBalance else repository.searchCustomers(currentQuery)
        }) { list ->
            currentList = list ?: emptyList()
            update()
        }

        addSource(_filterType) { filter ->
            currentFilter = filter
            update()
        }
    }

    fun setFilter(filterType: FilterType) {
        _filterType.value = filterType
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun insertCustomer(customer: Customer) = viewModelScope.launch {
        val id = repository.insertCustomer(customer)
        if (firebaseRepository.isUserLoggedIn()) {
            firebaseRepository.syncCustomer(customer.copy(id = id.toInt()))
        }
    }

    fun insertTransaction(transaction: Transaction) = viewModelScope.launch {
        repository.insertTransaction(transaction)
        // Note: transaction id might be 0 if not returned by insert. 
        // Room DAO currently returns void for insertTransaction.
        if (firebaseRepository.isUserLoggedIn()) {
            firebaseRepository.syncTransaction(transaction)
        }
    }

    // Milk Entry Actions
    fun insertMilkEntry(entry: com.example.nammasantheledger11.data.MilkEntry) = viewModelScope.launch {
        repository.insertMilkEntry(entry)
        
        if (firebaseRepository.isUserLoggedIn()) {
            firebaseRepository.syncMilkEntry(entry)
        }
        
        // Also add a corresponding transaction to the main ledger if it's not paid yet
        if (!entry.isPaid) {
            val transaction = Transaction(
                customerId = entry.customerId,
                amount = entry.totalAmount,
                type = "CREDIT",
                category = "MILK",
                notes = "Milk: ${entry.morningQuantity + entry.eveningQuantity}L (${entry.milkType})",
                date = entry.date
            )
            repository.insertTransaction(transaction)
            if (firebaseRepository.isUserLoggedIn()) {
                firebaseRepository.syncTransaction(transaction)
            }
        }
    }

    fun getMilkEntriesByCustomer(customerId: Int) = repository.getMilkEntriesByCustomer(customerId)

    fun getTodayMilkEntries() = repository.getMilkEntriesForToday()

    fun getTransactionsByCustomer(customerId: Int): LiveData<List<Transaction>> {
        return repository.getTransactionsByCustomer(customerId)
    }

    fun getCustomerBalance(customerId: Int): LiveData<Double?> {
        return repository.getCustomerBalance(customerId)
    }

    fun getCustomerMilkBalance(customerId: Int): LiveData<Double?> {
        return repository.getCustomerMilkBalance(customerId)
    }

    fun getCustomerGeneralBalance(customerId: Int): LiveData<Double?> {
        return repository.getCustomerGeneralBalance(customerId)
    }

    fun generateStatement(context: android.content.Context, customerName: String, transactions: List<Transaction>): String {
        val sb = StringBuilder()
        sb.append(context.getString(com.example.nammasantheledger11.R.string.statement_header, customerName)).append("\n")
        sb.append(context.getString(com.example.nammasantheledger11.R.string.statement_footer)).append("\n\n")
        
        var totalCredit = 0.0
        var totalPayment = 0.0
        
        val dateFormat = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
        
        transactions.forEach {
            val date = dateFormat.format(java.util.Date(it.date))
            val type = if (it.type == "CREDIT") 
                context.getString(com.example.nammasantheledger11.R.string.type_udari) 
            else 
                context.getString(com.example.nammasantheledger11.R.string.type_payment)
            
            sb.append(context.getString(com.example.nammasantheledger11.R.string.statement_line, date, type, it.amount)).append("\n")
            
            if (it.type == "CREDIT") totalCredit += it.amount else totalPayment += it.amount
        }
        
        sb.append("\n").append(context.getString(com.example.nammasantheledger11.R.string.statement_total_credit, totalCredit))
        sb.append("\n").append(context.getString(com.example.nammasantheledger11.R.string.statement_total_paid, totalPayment))
        sb.append("\n").append(context.getString(com.example.nammasantheledger11.R.string.statement_net_balance, totalCredit - totalPayment))
        sb.append("\n\n").append(context.getString(com.example.nammasantheledger11.R.string.statement_closing))
        
        return sb.toString()
    }

    suspend fun exportToCsv(context: android.content.Context): android.net.Uri? {
        val customers = repository.getAllCustomersWithBalanceList()
        if (customers.isEmpty()) return null

        val fileName = context.getString(
            com.example.nammasantheledger11.R.string.csv_filename,
            java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.getDefault()).format(java.util.Date())
        )

        val sb = StringBuilder()
        sb.append("${context.getString(com.example.nammasantheledger11.R.string.csv_header_name)},")
        sb.append("${context.getString(com.example.nammasantheledger11.R.string.csv_header_mobile)},")
        sb.append("${context.getString(com.example.nammasantheledger11.R.string.csv_header_balance)}\n")

        customers.forEach {
            sb.append("${it.customer.name},")
            sb.append("${it.customer.mobile},")
            sb.append("${it.balance ?: 0.0}\n")
        }

        return try {
            val file = java.io.File(context.cacheDir, fileName)
            file.writeText(sb.toString())
            androidx.core.content.FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
        } catch (e: Exception) {
            null
        }
    }

    data class SummaryData(val credit: Double, val payment: Double)
}
