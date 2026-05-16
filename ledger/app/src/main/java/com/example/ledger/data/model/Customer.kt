package com.example.ledger.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "customers")
data class Customer(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val mobile: String,
    val photoUri: String? = null,
    val address: String? = null,
    val customerType: String = "General", // Milk / General
    val deliveryGroup: String? = null, // Morning / Evening
    val morningQty: Double = 0.0,
    val eveningQty: Double = 0.0,
    val milkRate: Double = 0.0,
    val totalDue: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis()
)
