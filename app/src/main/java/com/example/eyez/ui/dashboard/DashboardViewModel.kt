package com.example.eyez.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.eyez.data.model.CompletionLog
import com.example.eyez.data.model.Exercise
import com.example.eyez.data.repository.CompletionRepository
import com.example.eyez.data.repository.ExerciseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class ExerciseWithProgress(
    val exercise: Exercise,
    val completionCount: Int
)

data class DashboardState(
    val exercises: List<ExerciseWithProgress> = emptyList(),
    val totalGoal: Int = 0,
    val currentProgress: Int = 0,
    val isGoalAchieved: Boolean = false
)

class DashboardViewModel(
    private val exerciseRepository: ExerciseRepository,
    private val completionRepository: CompletionRepository
) : ViewModel() {

    private val today = LocalDate.now()
    private val isMarking = MutableStateFlow(false)

    val uiState: StateFlow<DashboardState> = combine(
        exerciseRepository.allExercises,
        completionRepository.getLogsForDate(today)
    ) { exercises, logs ->
        val exerciseWithProgress = exercises.map { exercise ->
            val count = logs.count { it.exerciseId == exercise.id }
            ExerciseWithProgress(exercise, count)
        }
        
        val totalGoal = exercises.sumOf { it.dailyGoalFrequency }
        val currentProgress = exerciseWithProgress.sumOf { Math.min(it.completionCount, it.exercise.dailyGoalFrequency) }
        
        DashboardState(
            exercises = exerciseWithProgress,
            totalGoal = totalGoal,
            currentProgress = currentProgress,
            isGoalAchieved = totalGoal > 0 && currentProgress >= totalGoal
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardState()
    )

    fun markComplete(exerciseId: Long) {
        if (isMarking.value) return
        
        viewModelScope.launch {
            isMarking.value = true
            try {
                completionRepository.insertLog(
                    CompletionLog(
                        exerciseId = exerciseId,
                        date = today
                    )
                )
            } finally {
                isMarking.value = false
            }
        }
    }

    fun undoCompletion(exerciseId: Long) {
        if (isMarking.value) return
        
        viewModelScope.launch {
            isMarking.value = true
            try {
                completionRepository.undoLastLog(exerciseId, today)
            } finally {
                isMarking.value = false
            }
        }
    }
}

class DashboardViewModelFactory(
    private val exerciseRepository: ExerciseRepository,
    private val completionRepository: CompletionRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DashboardViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DashboardViewModel(exerciseRepository, completionRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
