package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.AttendanceSession
import com.example.data.model.Teacher
import com.example.data.repository.AttendFloRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class AttendFloViewModel(
    application: Application,
    private val repository: AttendFloRepository
) : AndroidViewModel(application) {

    // All Teachers
    val allTeachers: StateFlow<List<Teacher>> = repository.allTeachers
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Selected Teacher ID
    private val _selectedTeacherId = MutableStateFlow<Int?>(null)
    val selectedTeacherId: StateFlow<Int?> = _selectedTeacherId.asStateFlow()

    // Active Teacher details
    @OptIn(ExperimentalCoroutinesApi::class)
    val activeTeacher: StateFlow<Teacher?> = combine(allTeachers, selectedTeacherId) { teachers, id ->
        teachers.find { it.id == id } ?: teachers.firstOrNull()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    // Sessions for active teacher
    @OptIn(ExperimentalCoroutinesApi::class)
    val activeSessions: StateFlow<List<AttendanceSession>> = activeTeacher
        .flatMapLatest { teacher ->
            if (teacher != null) {
                repository.getSessionsForTeacher(teacher.id)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Calendar UI State
    private val _selectedDate = MutableStateFlow(getTodayDateString())
    val selectedDate: StateFlow<String> = _selectedDate.asStateFlow()

    private val _currentYear = MutableStateFlow(getCurrentYearInt())
    val currentYear: StateFlow<Int> = _currentYear.asStateFlow()

    private val _currentMonth = MutableStateFlow(getCurrentMonthInt()) // 1-indexed: 1 = Jan, 12 = Dec
    val currentMonth: StateFlow<Int> = _currentMonth.asStateFlow()

    init {
        // Automatically ensure there is at least one teacher and a selection is active
        viewModelScope.launch {
            allTeachers.collect { teachers ->
                if (teachers.isEmpty()) {
                    createDefaultTeacher()
                } else if (_selectedTeacherId.value == null) {
                    _selectedTeacherId.value = teachers.first().id
                }
            }
        }
    }

    private suspend fun createDefaultTeacher() {
        val newTeacher = Teacher(
            name = "Default Tutor",
            subject = "General Tutoring",
            ratePerSession = 1000.0,
            colorHex = "#6750A4"
        )
        val id = repository.insertTeacher(newTeacher)
        _selectedTeacherId.value = id.toInt()
    }

    fun selectTeacher(teacherId: Int) {
        _selectedTeacherId.value = teacherId
    }

    fun addTeacher(name: String, subject: String, ratePerSession: Double, colorHex: String = "#6750A4") {
        viewModelScope.launch {
            val newTeacher = Teacher(
                name = name,
                subject = subject,
                ratePerSession = ratePerSession,
                colorHex = colorHex
            )
            val id = repository.insertTeacher(newTeacher)
            _selectedTeacherId.value = id.toInt()
        }
    }

    fun updateTeacher(id: Int, name: String, subject: String, ratePerSession: Double, colorHex: String) {
        viewModelScope.launch {
            val updated = Teacher(
                id = id,
                name = name,
                subject = subject,
                ratePerSession = ratePerSession,
                colorHex = colorHex
            )
            repository.updateTeacher(updated)
        }
    }

    fun deleteTeacher(teacher: Teacher) {
        viewModelScope.launch {
            repository.deleteTeacher(teacher)
            // Clear or reset selection
            val teachers = repository.getAllTeachersOnce()
            if (teachers.isNotEmpty()) {
                _selectedTeacherId.value = teachers.first().id
            } else {
                _selectedTeacherId.value = null
            }
        }
    }

    fun selectDate(dateStr: String) {
        _selectedDate.value = dateStr
    }

    fun selectDateAndNavigate(dateStr: String) {
        _selectedDate.value = dateStr
        try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val date = sdf.parse(dateStr)
            if (date != null) {
                val cal = Calendar.getInstance()
                cal.time = date
                _currentYear.value = cal.get(Calendar.YEAR)
                _currentMonth.value = cal.get(Calendar.MONTH) + 1
            }
        } catch (e: Exception) {
            // ignore
        }
    }

    fun nextMonth() {
        if (_currentMonth.value == 12) {
            _currentMonth.value = 1
            _currentYear.value += 1
        } else {
            _currentMonth.value += 1
        }
    }

    fun prevMonth() {
        if (_currentMonth.value == 1) {
            _currentMonth.value = 12
            _currentYear.value -= 1
        } else {
            _currentMonth.value -= 1
        }
    }

    fun toggleAttendance(dateStr: String, notes: String = "") {
        viewModelScope.launch {
            val teacher = activeTeacher.value ?: return@launch
            val existing = repository.getSessionByDateAndTeacher(dateStr, teacher.id)
            if (existing != null) {
                repository.deleteSession(existing)
            } else {
                val session = AttendanceSession(
                    date = dateStr,
                    notes = notes,
                    teacherId = teacher.id,
                    sessionValue = teacher.ratePerSession
                )
                repository.insertSession(session)
            }
        }
    }

    fun updateSessionNotes(dateStr: String, notes: String) {
        viewModelScope.launch {
            val teacher = activeTeacher.value ?: return@launch
            val existing = repository.getSessionByDateAndTeacher(dateStr, teacher.id)
            if (existing != null) {
                val updated = existing.copy(notes = notes)
                repository.insertSession(updated)
            } else {
                val session = AttendanceSession(
                    date = dateStr,
                    notes = notes,
                    teacherId = teacher.id,
                    sessionValue = teacher.ratePerSession
                )
                repository.insertSession(session)
            }
        }
    }

    fun updateSessionDetails(dateStr: String, notes: String, rate: Double) {
        viewModelScope.launch {
            val teacher = activeTeacher.value ?: return@launch
            val existing = repository.getSessionByDateAndTeacher(dateStr, teacher.id)
            if (existing != null) {
                val updated = existing.copy(notes = notes, sessionValue = rate)
                repository.insertSession(updated)
            } else {
                val session = AttendanceSession(
                    date = dateStr,
                    notes = notes,
                    teacherId = teacher.id,
                    sessionValue = rate
                )
                repository.insertSession(session)
            }
        }
    }

    fun updateSession(session: AttendanceSession) {
        viewModelScope.launch {
            repository.insertSession(session)
        }
    }

    fun deleteSession(session: AttendanceSession) {
        viewModelScope.launch {
            repository.deleteSession(session)
        }
    }

    fun clearAllSessionsForActiveTeacher() {
        viewModelScope.launch {
            val teacher = activeTeacher.value ?: return@launch
            repository.deleteAllSessionsForTeacher(teacher.id)
        }
    }

    fun toggleSessionPaid(session: AttendanceSession) {
        viewModelScope.launch {
            val updated = session.copy(isPaid = !session.isPaid)
            repository.insertSession(updated)
        }
    }

    fun markAllUnpaidAsPaid() {
        viewModelScope.launch {
            val teacher = activeTeacher.value ?: return@launch
            val sessions = activeSessions.value
            sessions.forEach { session ->
                if (!session.isPaid) {
                    repository.insertSession(session.copy(isPaid = true))
                }
            }
        }
    }

    // Helper functions
    companion object {
        fun getTodayDateString(): String {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            return sdf.format(Date())
        }

        private fun getCurrentYearInt(): Int {
            val cal = Calendar.getInstance()
            return cal.get(Calendar.YEAR)
        }

        private fun getCurrentMonthInt(): Int {
            val cal = Calendar.getInstance()
            return cal.get(Calendar.MONTH) + 1 // Calendar is 0-indexed
        }
    }
}

class AttendFloViewModelFactory(
    private val application: Application,
    private val repository: AttendFloRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AttendFloViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AttendFloViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
