package com.example.nammasantheledger.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "customers")
data class Customer(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val mobile: String,
    val address: String? = null,
    val photoUri: String? = null,
    val morningQty: Double = 0.0,
    val eveningQty: Double = 0.0,
    val ratePerLiter: Double = 0.0,
    val groupName: String? = null,
    val balance: Double = 0.0
)
