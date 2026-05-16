package com.example.nimmaguru123.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "appreciations")
data class AppreciationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val senderName: String,
    val mentorName: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis()
)
