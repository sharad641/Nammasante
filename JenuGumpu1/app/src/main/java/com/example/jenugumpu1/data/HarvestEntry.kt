package com.jenugumpu.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "harvest_entries")
data class HarvestEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val harvesterName: String,
    val dateMillis: Long,
    val locationName: String,
    val quantityKg: Float,
    val floralSource: String,   // e.g. "Coffee Blossom", "Wildflower"
    val grade: String,          // "A", "B", or "C"
    val batchId: String,        // e.g. "JG-2025-047"
    val notes: String = ""
)