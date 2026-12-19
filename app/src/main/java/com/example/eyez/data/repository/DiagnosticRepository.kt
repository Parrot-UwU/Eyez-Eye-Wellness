package com.example.eyez.data.repository

import com.example.eyez.data.dao.DiagnosticDao
import com.example.eyez.data.model.DiagnosticResult
import kotlinx.coroutines.flow.Flow

class DiagnosticRepository(private val diagnosticDao: DiagnosticDao) {
    val allResults: Flow<List<DiagnosticResult>> = diagnosticDao.getAllResults()

    suspend fun insertResult(result: DiagnosticResult) {
        diagnosticDao.insertResult(result)
    }

    suspend fun clearAll() {
        diagnosticDao.deleteAllResults()
    }
}
