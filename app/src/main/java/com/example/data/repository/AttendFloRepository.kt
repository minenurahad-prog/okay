package com.example.data.repository

import com.example.data.db.AttendanceSessionDao
import com.example.data.db.TeacherDao
import com.example.data.model.AttendanceSession
import com.example.data.model.Teacher
import kotlinx.coroutines.flow.Flow

class AttendFloRepository(
    private val teacherDao: TeacherDao,
    private val attendanceSessionDao: AttendanceSessionDao
) {
    val allTeachers: Flow<List<Teacher>> = teacherDao.getAllTeachers()
    
    val allSessions: Flow<List<AttendanceSession>> = attendanceSessionDao.getAllSessions()

    fun getSessionsForTeacher(teacherId: Int): Flow<List<AttendanceSession>> {
        return attendanceSessionDao.getSessionsForTeacher(teacherId)
    }

    suspend fun getSessionsForTeacherOnce(teacherId: Int): List<AttendanceSession> {
        return attendanceSessionDao.getSessionsForTeacherOnce(teacherId)
    }

    suspend fun getAllTeachersOnce(): List<Teacher> {
        return teacherDao.getAllTeachersOnce()
    }

    suspend fun getTeacherById(id: Int): Teacher? {
        return teacherDao.getTeacherById(id)
    }

    suspend fun insertTeacher(teacher: Teacher): Long {
        return teacherDao.insertTeacher(teacher)
    }

    suspend fun updateTeacher(teacher: Teacher) {
        teacherDao.updateTeacher(teacher)
    }

    suspend fun deleteTeacher(teacher: Teacher) {
        attendanceSessionDao.deleteAllSessionsForTeacher(teacher.id)
        teacherDao.deleteTeacher(teacher)
    }

    suspend fun insertSession(session: AttendanceSession) {
        attendanceSessionDao.insertSession(session)
    }

    suspend fun deleteSession(session: AttendanceSession) {
        attendanceSessionDao.deleteSession(session)
    }

    suspend fun getSessionByDateAndTeacher(date: String, teacherId: Int): AttendanceSession? {
        return attendanceSessionDao.getSessionByDateAndTeacher(date, teacherId)
    }

    suspend fun deleteSessionByDateAndTeacher(date: String, teacherId: Int) {
        attendanceSessionDao.deleteSessionByDateAndTeacher(date, teacherId)
    }

    suspend fun deleteAllSessionsForTeacher(teacherId: Int) {
        attendanceSessionDao.deleteAllSessionsForTeacher(teacherId)
    }
}
