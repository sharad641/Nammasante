package com.example.nammasantheledger11.data

import androidx.room.Embedded

data class CustomerWithBalance(
    @Embedded val customer: Customer,
    val balance: Double?
)
