package com.example.eyez.ui.wellness

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.eyez.data.model.DiagnosticResult
import com.example.eyez.data.repository.DiagnosticRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WellnessViewModel(private val repository: DiagnosticRepository) : ViewModel() {
    val diagnosticResults: StateFlow<List<DiagnosticResult>> = repository.allResults
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun saveResult(type: String, result: String) {
        viewModelScope.launch {
            repository.insertResult(DiagnosticResult(type = type, result = result))
        }
    }
}

class WellnessViewModelFactory(private val repository: DiagnosticRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(WellnessViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return WellnessViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
