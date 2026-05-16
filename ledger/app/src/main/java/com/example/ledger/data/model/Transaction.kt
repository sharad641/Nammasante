package com.example.ledger.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerId: Long,
    val amount: Double,
    val quantity: Double = 0.0,
    val type: String, // Credit (Udari) / Payment (Got)
    val notes: String? = null,
    val date: String,
    val time: String,
    val category: String, // Milk / General
    val timestamp: Long = System.currentTimeMillis()
)
