package com.example.nimmaguru123.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MentorDao {
    @Query("SELECT * FROM mentors WHERE status = 'approved'")
    fun getApprovedMentors(): Flow<List<MentorEntity>>

    @Query("SELECT * FROM mentors WHERE status = 'pending'")
    fun getPendingMentors(): Flow<List<MentorEntity>>

    @Query("SELECT * FROM mentors")
    fun getAllMentors(): Flow<List<MentorEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMentor(mentor: MentorEntity)

    @Update
    suspend fun updateMentor(mentor: MentorEntity)

    @Delete
    suspend fun deleteMentor(mentor: MentorEntity)

    @Query("SELECT COUNT(*) FROM mentors WHERE status = 'pending'")
    fun getPendingCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM mentors WHERE status = 'approved'")
    fun getApprovedCount(): Flow<Int>
}
