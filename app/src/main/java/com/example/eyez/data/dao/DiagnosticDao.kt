package com.example.eyez.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.eyez.data.model.DiagnosticResult
import kotlinx.coroutines.flow.Flow

@Dao
interface DiagnosticDao {
    @Query("SELECT * FROM diagnostic_results ORDER BY timestamp DESC")
    fun getAllResults(): Flow<List<DiagnosticResult>>

    @Query("SELECT * FROM diagnostic_results")
    fun getAllResultsSync(): List<DiagnosticResult>

    @Insert
    suspend fun insertResult(result: DiagnosticResult)

    @Query("DELETE FROM diagnostic_results")
    suspend fun deleteAllResults()
}
