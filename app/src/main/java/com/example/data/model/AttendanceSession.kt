package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "attendance_sessions")
data class AttendanceSession(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String, // "YYYY-MM-DD"
    val notes: String = "",
    val teacherId: Int, // Links to a specific Teacher
    val sessionValue: Double = 1000.0, // Auto-copied from teacher's session rate
    val isPaid: Boolean = false // Allows marking dates as settled/paid
)
