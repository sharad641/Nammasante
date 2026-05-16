package com.example.nimmaguru123.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppreciationDao {
    @Query("SELECT * FROM appreciations ORDER BY timestamp DESC")
    fun getAllAppreciations(): Flow<List<AppreciationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppreciation(appreciation: AppreciationEntity)

    @Delete
    suspend fun deleteAppreciation(appreciation: AppreciationEntity)
}
