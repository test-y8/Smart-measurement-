package com.example.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "custom_formulas")
data class CustomFormulaEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val expression: String,
    val variables: String, // Comma-separated variable names, e.g. "a, b" or "m, c"
    val description: String,
    val category: String = "CUSTOM",
    val timestamp: Long = System.currentTimeMillis()
)
