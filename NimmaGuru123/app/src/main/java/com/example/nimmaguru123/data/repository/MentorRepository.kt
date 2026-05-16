package com.example.nimmaguru123.data.repository

import com.example.nimmaguru123.data.local.MentorDao
import com.example.nimmaguru123.data.local.MentorEntity
import kotlinx.coroutines.flow.Flow

class MentorRepository(private val mentorDao: MentorDao) {
    val approvedMentors: Flow<List<MentorEntity>> = mentorDao.getApprovedMentors()
    val pendingMentors: Flow<List<MentorEntity>> = mentorDao.getPendingMentors()
    val pendingCount: Flow<Int> = mentorDao.getPendingCount()
    val approvedCount: Flow<Int> = mentorDao.getApprovedCount()

    suspend fun registerMentor(mentor: MentorEntity) {
        mentorDao.insertMentor(mentor)
    }

    suspend fun updateMentor(mentor: MentorEntity) {
        mentorDao.updateMentor(mentor)
    }

    suspend fun deleteMentor(mentor: MentorEntity) {
        mentorDao.deleteMentor(mentor)
    }
}
