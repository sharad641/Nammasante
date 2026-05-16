package com.example.nammasantheledger.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerId: Long,
    val amount: Double,
    val quantity: Double = 0.0,
    val unit: String? = null,
    val type: String, // "Credit", "Payment", "Milk Entry"
    val notes: String? = null,
    val date: Long, // timestamp
    val time: String? = null
)
