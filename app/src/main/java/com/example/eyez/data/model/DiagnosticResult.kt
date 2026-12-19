package com.example.eyez.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "diagnostic_results")
data class DiagnosticResult(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // "Astigmatism", "Contrast", "Color"
    val result: String,
    val timestamp: Long = System.currentTimeMillis()
)
