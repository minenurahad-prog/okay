package com.example.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.AttendanceSession
import kotlinx.coroutines.flow.Flow

@Dao
interface AttendanceSessionDao {
    @Query("SELECT * FROM attendance_sessions WHERE teacherId = :teacherId ORDER BY date ASC")
    fun getSessionsForTeacher(teacherId: Int): Flow<List<AttendanceSession>>

    @Query("SELECT * FROM attendance_sessions WHERE teacherId = :teacherId ORDER BY date ASC")
    suspend fun getSessionsForTeacherOnce(teacherId: Int): List<AttendanceSession>

    @Query("SELECT * FROM attendance_sessions ORDER BY date DESC")
    fun getAllSessions(): Flow<List<AttendanceSession>>

    @Query("SELECT * FROM attendance_sessions WHERE date = :date AND teacherId = :teacherId LIMIT 1")
    suspend fun getSessionByDateAndTeacher(date: String, teacherId: Int): AttendanceSession?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: AttendanceSession)

    @Delete
    suspend fun deleteSession(session: AttendanceSession)

    @Query("DELETE FROM attendance_sessions WHERE date = :date AND teacherId = :teacherId")
    suspend fun deleteSessionByDateAndTeacher(date: String, teacherId: Int)

    @Query("DELETE FROM attendance_sessions WHERE teacherId = :teacherId")
    suspend fun deleteAllSessionsForTeacher(teacherId: Int)
}
