package com.example.gradetrack.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gradetrack.data.entity.Student
import com.example.gradetrack.data.local.SessionManager
import com.example.gradetrack.data.repository.GradeTrackRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModel(
    private val repository: GradeTrackRepository,
    sessionManager: SessionManager
) : ViewModel() {

    private val studentIdFlow = sessionManager.studentIdFlow.filterNotNull()

    val studentProfile: StateFlow<Student?> = studentIdFlow.flatMapLatest { studentId ->
        repository.getStudentById(studentId)
    }.stateIn(viewModelScope, SharingStarted.Lazily, null)

    val latestSemester: StateFlow<String> = studentIdFlow.flatMapLatest { studentId ->
        repository.getSemestersForStudent(studentId).map { semesters ->
            semesters.maxByOrNull { it.semesterId }?.semesterName ?: "N/A"
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, "N/A")

    val latestYear: StateFlow<String> = studentIdFlow.flatMapLatest { studentId ->
        repository.getSemestersForStudent(studentId).map { semesters ->
            semesters.maxByOrNull { it.semesterId }?.year?.toString() ?: "N/A"
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, "N/A")

    fun updateProfile(updatedStudent: Student) {
        viewModelScope.launch {
            repository.updateStudent(updatedStudent)
        }
    }
}