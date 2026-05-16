package com.jenugumpu.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "batch_records")
data class BatchRecord(
    @PrimaryKey
    val batchId: String,        // e.g. "JG-2025-047"
    val floralSource: String,
    val grade: String,
    val totalQuantityKg: Float,
    val harvesterName: String,
    val locationName: String,
    val dateMillis: Long,
    val status: String          // "Pending", "Filtering", "Ready to Ship", "Sold"
)