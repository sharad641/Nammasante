package com.example.nimmaguru123.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mentors")
data class MentorEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val subject: String,
    val village: String,
    val category: String,
    val experience: String,
    val phone: String,
    val status: String = "pending" // pending, approved
)
