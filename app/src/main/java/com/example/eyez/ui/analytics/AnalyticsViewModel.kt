package com.example.eyez.ui.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.eyez.data.model.CompletionLog
import com.example.eyez.data.model.Exercise
import com.example.eyez.data.repository.CompletionRepository
import com.example.eyez.data.repository.ExerciseRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class DayActivity(
    val date: LocalDate,
    val completionCount: Int,
    val totalGoal: Int,
    val isGoalAchieved: Boolean
)

data class AnalyticsState(
    val activityMap: Map<LocalDate, DayActivity> = emptyMap(),
    val currentStreak: Int = 0,
    val historyLogs: List<DayActivity> = emptyList()
)

class AnalyticsViewModel(
    private val exerciseRepository: ExerciseRepository,
    private val completionRepository: CompletionRepository
) : ViewModel() {

    val uiState: StateFlow<AnalyticsState> = combine(
        exerciseRepository.allExercises,
        completionRepository.getAllLogs()
    ) { exercises, logs ->
        val logsByDate = logs.groupBy { it.date }
        val activityMap = mutableMapOf<LocalDate, DayActivity>()
        
        val totalGoal = exercises.sumOf { it.dailyGoalFrequency }
        
        // Process last 365 days
        val today = LocalDate.now()
        for (i in 0..365) {
            val date = today.minusDays(i.toLong())
            val dayLogs = logsByDate[date] ?: emptyList()
            
            // Calculate progress for that specific day
            // Note: This assumes exercises haven't changed. In a real app, we might store the goal with the log.
            val currentProgress = if (totalGoal > 0) {
                 exercises.sumOf { exercise ->
                    val count = dayLogs.count { it.exerciseId == exercise.id }
                    Math.min(count, exercise.dailyGoalFrequency)
                }
            } else 0

            activityMap[date] = DayActivity(
                date = date,
                completionCount = dayLogs.size,
                totalGoal = totalGoal,
                isGoalAchieved = totalGoal > 0 && currentProgress >= totalGoal
            )
        }

        val historyLogs = activityMap.values.filter { it.completionCount > 0 }.sortedByDescending { it.date }
        
        AnalyticsState(
            activityMap = activityMap,
            currentStreak = calculateStreak(activityMap),
            historyLogs = historyLogs
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AnalyticsState()
    )

    private fun calculateStreak(activityMap: Map<LocalDate, DayActivity>): Int {
        var streak = 0
        var date = LocalDate.now()
        
        while (activityMap[date]?.isGoalAchieved == true) {
            streak++
            date = date.minusDays(1)
        }
        
        // If today is not achieved, check yesterday to keep the streak alive until the day ends
        if (streak == 0) {
            date = LocalDate.now().minusDays(1)
            while (activityMap[date]?.isGoalAchieved == true) {
                streak++
                date = date.minusDays(1)
            }
        }
        
        return streak
    }
}

class AnalyticsViewModelFactory(
    private val exerciseRepository: ExerciseRepository,
    private val completionRepository: CompletionRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AnalyticsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AnalyticsViewModel(exerciseRepository, completionRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
