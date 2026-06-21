package com.example.gradetrack.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gradetrack.data.entity.Semester
import com.example.gradetrack.data.local.SessionManager
import com.example.gradetrack.data.repository.GradeTrackRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class SemesterViewModel(
    private val repository: GradeTrackRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val studentIdFlow = sessionManager.studentIdFlow.filterNotNull()

    val semesters: StateFlow<List<Semester>> = studentIdFlow.flatMapLatest { studentId ->
        repository.getSemestersForStudent(studentId)
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun addSemester(name: String, year: Int) {
        viewModelScope.launch {
            val studentId = sessionManager.studentIdFlow.firstOrNull() ?: return@launch
            repository.insertSemester(
                Semester(studentId = studentId, semesterName = name, year = year)
            )
        }
    }

    fun updateSemester(semester: Semester) {
        viewModelScope.launch {
            repository.updateSemester(semester)
        }
    }

    fun deleteSemester(semester: Semester) {
        viewModelScope.launch {
            repository.deleteSemester(semester)
        }
    }
}