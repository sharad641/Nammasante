package com.jenugumpu.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.jenugumpu.data.entity.HarvestEntry

@Dao
interface HarvestDao {

    // ── INSERT / UPDATE / DELETE ──────────────────────────────────────────────

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: HarvestEntry)

    @Update
    suspend fun update(entry: HarvestEntry)

    @Delete
    suspend fun delete(entry: HarvestEntry)

    // ── QUERIES ───────────────────────────────────────────────────────────────

    @Query("SELECT * FROM harvest_entries ORDER BY dateMillis DESC")
    fun getAllEntries(): LiveData<List<HarvestEntry>>

    /** Total collective stock across ALL members */
    @Query("SELECT COALESCE(SUM(quantityKg), 0) FROM harvest_entries")
    fun getTotalCollectiveStock(): LiveData<Float>

    /** Stock grouped by floral source */
    @Query("SELECT COALESCE(SUM(quantityKg), 0) FROM harvest_entries WHERE floralSource = :source")
    fun getStockByFloralSource(source: String): LiveData<Float>

    /** Stock grouped by grade */
    @Query("SELECT COALESCE(SUM(quantityKg), 0) FROM harvest_entries WHERE grade = :grade")
    fun getStockByGrade(grade: String): LiveData<Float>

    /** Recent entries for the home screen (last 10) */
    @Query("SELECT * FROM harvest_entries ORDER BY dateMillis DESC LIMIT 10")
    fun getRecentEntries(): LiveData<List<HarvestEntry>>

    /** Count of unique members (harvesters) */
    @Query("SELECT COUNT(DISTINCT harvesterName) FROM harvest_entries")
    fun getMemberCount(): LiveData<Int>
}