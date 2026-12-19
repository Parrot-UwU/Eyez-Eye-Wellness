package com.example.eyez.data.repository

import com.example.eyez.data.dao.CompletionDao
import com.example.eyez.data.model.CompletionLog
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class CompletionRepository(private val completionDao: CompletionDao) {
    fun getLogsForDate(date: LocalDate): Flow<List<CompletionLog>> = 
        completionDao.getLogsForDate(date)

    suspend fun insertLog(log: CompletionLog) {
        completionDao.insertLog(log)
    }

    suspend fun undoLastLog(exerciseId: Long, date: LocalDate) {
        completionDao.deleteLatestLogForExercise(exerciseId, date)
    }

    suspend fun getCompletionCount(exerciseId: Long, date: LocalDate): Int =
        completionDao.getCompletionCount(exerciseId, date)

    fun getAllLogs(): Flow<List<CompletionLog>> = completionDao.getAllLogs()
}
