package com.example.nammasantheledger11.repository

import com.example.nammasantheledger11.data.Customer
import com.example.nammasantheledger11.data.Transaction
import com.example.nammasantheledger11.data.MilkEntry
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirebaseRepository {
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val userId: String?
        get() = auth.currentUser?.uid

    fun isUserLoggedIn(): Boolean = auth.currentUser != null

    suspend fun syncCustomer(customer: Customer) {
        val uid = userId ?: return
        val customerMap = hashMapOf(
            "id" to customer.id,
            "name" to customer.name,
            "mobile" to customer.mobile,
            "createdAt" to customer.createdAt,
            "milkDeliveryGroup" to customer.milkDeliveryGroup,
            "dailyMorningQuantity" to customer.dailyMorningQuantity,
            "dailyEveningQuantity" to customer.dailyEveningQuantity,
            "preferredMilkType" to customer.preferredMilkType,
            "ratePerLiter" to customer.ratePerLiter,
            "isSubscriptionActive" to customer.isSubscriptionActive
        )
        
        firestore.collection("users").document(uid)
            .collection("customers").document(customer.id.toString())
            .set(customerMap)
            .await()
    }

    suspend fun syncTransaction(transaction: Transaction) {
        val uid = userId ?: return
        val transactionMap = hashMapOf(
            "id" to transaction.id,
            "customerId" to transaction.customerId,
            "amount" to transaction.amount,
            "type" to transaction.type,
            "category" to transaction.category,
            "notes" to transaction.notes,
            "date" to transaction.date
        )

        firestore.collection("users").document(uid)
            .collection("transactions").document(transaction.id.toString())
            .set(transactionMap)
            .await()
    }

    suspend fun syncMilkEntry(entry: MilkEntry) {
        val uid = userId ?: return
        val entryMap = hashMapOf(
            "id" to entry.id,
            "customerId" to entry.customerId,
            "morningQuantity" to entry.morningQuantity,
            "eveningQuantity" to entry.eveningQuantity,
            "milkType" to entry.milkType,
            "pricePerLiter" to entry.pricePerLiter,
            "totalAmount" to entry.totalAmount,
            "isPaid" to entry.isPaid,
            "date" to entry.date
        )

        firestore.collection("users").document(uid)
            .collection("milk_entries").document(entry.id.toString())
            .set(entryMap)
            .await()
    }
}
