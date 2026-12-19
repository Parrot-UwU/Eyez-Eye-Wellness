package com.example.eyez.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.eyez.data.model.CompletionLog
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface CompletionDao {
    @Query("SELECT * FROM completion_logs WHERE date = :date")
    fun getLogsForDate(date: LocalDate): Flow<List<CompletionLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: CompletionLog)

    @Query("SELECT COUNT(*) FROM completion_logs WHERE exerciseId = :exerciseId AND date = :date")
    suspend fun getCompletionCount(exerciseId: Long, date: LocalDate): Int

    @Query("SELECT * FROM completion_logs")
    fun getAllLogs(): Flow<List<CompletionLog>>

    @Query("SELECT * FROM completion_logs")
    fun getAllLogsSync(): List<CompletionLog>

    @Query("DELETE FROM completion_logs WHERE id = (SELECT id FROM completion_logs WHERE exerciseId = :exerciseId AND date = :date ORDER BY id DESC LIMIT 1)")
    suspend fun deleteLatestLogForExercise(exerciseId: Long, date: LocalDate)
}
