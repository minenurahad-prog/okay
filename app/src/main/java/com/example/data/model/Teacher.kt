package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "teachers")
data class Teacher(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val subject: String = "",
    val ratePerSession: Double = 1000.0,
    val colorHex: String = "#6750A4" // Personalized styling for each teacher's calendar
)
