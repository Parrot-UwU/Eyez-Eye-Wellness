package com.example.eyez.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.eyez.data.dao.CompletionDao
import com.example.eyez.data.dao.DiagnosticDao
import com.example.eyez.data.dao.ExerciseDao
import com.example.eyez.data.dao.TaskDao
import com.example.eyez.data.model.CompletionLog
import com.example.eyez.data.model.DiagnosticResult
import com.example.eyez.data.model.Exercise
import com.example.eyez.data.model.Task
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [Exercise::class, CompletionLog::class, DiagnosticResult::class, Task::class], version = 6, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun exerciseDao(): ExerciseDao
    abstract fun completionDao(): CompletionDao
    abstract fun diagnosticDao(): DiagnosticDao
    abstract fun taskDao(): TaskDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "eyez_database"
                )
                .addCallback(DatabaseCallback(context))
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(private val context: Context) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        prepopulateExercises(database.exerciseDao())
                    }
                }
            }

            override fun onOpen(db: SupportSQLiteDatabase) {
                super.onOpen(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        val exerciseDao = database.exerciseDao()
                        if (exerciseDao.getAllExercisesSync().isEmpty()) {
                            prepopulateExercises(exerciseDao)
                        }
                    }
                }
            }

            private suspend fun prepopulateExercises(exerciseDao: ExerciseDao) {
                val defaultExercises = listOf(
                    Exercise(name = "Up - Down", instructions = "Move your eyes slowly up and down.", dailyGoalFrequency = 3, tags = listOf("Basic")),
                    Exercise(name = "Left - Right", instructions = "Move your eyes slowly from left to right.", dailyGoalFrequency = 3, tags = listOf("Basic")),
                    Exercise(name = "Fast Blinking", instructions = "Blink your eyes rapidly for 30 seconds.", dailyGoalFrequency = 2, tags = listOf("Relaxation")),
                    Exercise(name = "Eye Hand Massage", instructions = "Rub your palms together and place them over your closed eyes.", dailyGoalFrequency = 2, tags = listOf("Relaxation")),
                    Exercise(name = "Eye Pushup", instructions = "Focus on a small object at arm's length, then slowly move it closer to your nose.", dailyGoalFrequency = 5, tags = listOf("Focus")),
                    Exercise(name = "Pencil Focus", instructions = "Focus on a pencil held at arm's length, then focus on something in the distance.", dailyGoalFrequency = 5, tags = listOf("Focus")),
                    Exercise(name = "Clockwise - Anticlockwise", instructions = "Roll your eyes in a slow circle, clockwise then anticlockwise.", dailyGoalFrequency = 3, tags = listOf("Flexibility")),
                    Exercise(name = "Up Right - Down Left", instructions = "Move your eyes diagonally from top-right to bottom-left.", dailyGoalFrequency = 3, tags = listOf("Flexibility")),
                    Exercise(name = "Up Left - Down Right", instructions = "Move your eyes diagonally from top-left to bottom-right.", dailyGoalFrequency = 3, tags = listOf("Flexibility"))
                )
                defaultExercises.forEach { exerciseDao.insertExercise(it) }
            }
        }
    }
}
