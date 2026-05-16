package com.example.nammasantheledger11.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "milk_entries",
    foreignKeys = [
        ForeignKey(
            entity = Customer::class,
            parentColumns = ["id"],
            childColumns = ["customerId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("customerId")]
)
data class MilkEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerId: Int,
    val date: Long, // Timestamp for the day
    val morningQuantity: Float = 0f, // in liters
    val eveningQuantity: Float = 0f, // in liters
    val milkType: String = "Buffalo", // Buffalo, Cow, Mixed
    val pricePerLiter: Double,
    val totalAmount: Double,
    val isPaid: Boolean = false,
    val extraItemsAmount: Double = 0.0,
    val notes: String? = null
)
