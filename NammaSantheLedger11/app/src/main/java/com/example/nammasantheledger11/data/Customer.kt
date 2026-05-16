package com.example.nammasantheledger11.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "customers")
data class Customer(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val mobile: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val milkDeliveryGroup: String? = null, // e.g., "Morning Route", "Evening Route"
    val dailyMorningQuantity: Float = 0f,
    val dailyEveningQuantity: Float = 0f,
    val preferredMilkType: String = "Buffalo",
    val ratePerLiter: Double = 0.0,
    val isSubscriptionActive: Boolean = true
)
