package com.jenugumpu.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.jenugumpu.data.dao.BatchDao
import com.jenugumpu.data.dao.HarvestDao
import com.jenugumpu.data.entity.BatchRecord
import com.jenugumpu.data.entity.HarvestEntry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [HarvestEntry::class, BatchRecord::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun harvestDao(): HarvestDao
    abstract fun batchDao(): BatchDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "jenu_gumpu_db"
                )
                    .addCallback(DatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    /** Pre-populate with sample data on first launch */
    private class DatabaseCallback : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    populateSampleData(database.harvestDao(), database.batchDao())
                }
            }
        }

        suspend fun populateSampleData(harvestDao: HarvestDao, batchDao: BatchDao) {
            val now = System.currentTimeMillis()
            val day = 86_400_000L

            harvestDao.insert(HarvestEntry(
                harvesterName = "Ravi K.",
                dateMillis = now - day,
                locationName = "Sakleshpur, Hassan",
                quantityKg = 42f,
                floralSource = "Coffee Blossom",
                grade = "A",
                batchId = "JG-2025-047"
            ))
            harvestDao.insert(HarvestEntry(
                harvesterName = "Meena T.",
                dateMillis = now - 2 * day,
                locationName = "Kodagu Forest",
                quantityKg = 28f,
                floralSource = "Wildflower",
                grade = "B",
                batchId = "JG-2025-046"
            ))
            harvestDao.insert(HarvestEntry(
                harvesterName = "Group Lot",
                dateMillis = now - 4 * day,
                locationName = "Shimoga Range",
                quantityKg = 65f,
                floralSource = "Eucalyptus",
                grade = "B",
                batchId = "JG-2025-044"
            ))

            batchDao.insert(BatchRecord(
                batchId = "JG-2025-047",
                floralSource = "Coffee Blossom",
                grade = "A",
                totalQuantityKg = 42f,
                harvesterName = "Ravi K.",
                locationName = "Sakleshpur",
                dateMillis = now - day,
                status = "Ready to Ship"
            ))
            batchDao.insert(BatchRecord(
                batchId = "JG-2025-046",
                floralSource = "Wildflower",
                grade = "B",
                totalQuantityKg = 28f,
                harvesterName = "Meena T.",
                locationName = "Kodagu",
                dateMillis = now - 2 * day,
                status = "Filtering"
            ))
            batchDao.insert(BatchRecord(
                batchId = "JG-2025-044",
                floralSource = "Eucalyptus",
                grade = "B",
                totalQuantityKg = 65f,
                harvesterName = "Group Lot",
                locationName = "Shimoga",
                dateMillis = now - 4 * day,
                status = "Ready to Ship"
            ))
        }
    }
}