package com.example.nimmaguru123.data.repository

import com.example.nimmaguru123.data.local.AppreciationDao
import com.example.nimmaguru123.data.local.AppreciationEntity
import kotlinx.coroutines.flow.Flow

class AppreciationRepository(private val appreciationDao: AppreciationDao) {
    val allAppreciations: Flow<List<AppreciationEntity>> = appreciationDao.getAllAppreciations()

    suspend fun addAppreciation(appreciation: AppreciationEntity) {
        appreciationDao.insertAppreciation(appreciation)
    }

    suspend fun deleteAppreciation(appreciation: AppreciationEntity) {
        appreciationDao.deleteAppreciation(appreciation)
    }
}
