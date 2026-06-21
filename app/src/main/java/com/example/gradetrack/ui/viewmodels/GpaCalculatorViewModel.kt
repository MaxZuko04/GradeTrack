package com.example.gradetrack.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gradetrack.data.entity.Course
import com.example.gradetrack.data.local.SessionManager
import com.example.gradetrack.data.repository.GradeTrackRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@OptIn(ExperimentalCoroutinesApi::class)
class GpaCalculatorViewModel(
    private val repository: GradeTrackRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    val allStudentCourses: StateFlow<List<Course>> = sessionManager.studentIdFlow
        .filterNotNull()
        .flatMapLatest { studentId ->
            repository.getAllCoursesForStudent(studentId)
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val cumulativeGpa: StateFlow<Float> = allStudentCourses.map { courses ->
        calculateGpa(courses)
    }.stateIn(viewModelScope, SharingStarted.Lazily, 0f)

    fun getSemesterGpa(semesterId: Int): StateFlow<Float> {
        return repository.getCoursesForSemester(semesterId).map { courses ->
            calculateGpa(courses)
        }.stateIn(viewModelScope, SharingStarted.Lazily, 0f)
    }

    private fun calculateGpa(courses: List<Course>): Float {
        var totalQualityPoints = 0f
        var totalCreditHours = 0

        for (course in courses) {
            totalQualityPoints += (course.gradePoint * course.creditHours)
            totalCreditHours += course.creditHours
        }

        return if (totalCreditHours == 0) 0f else totalQualityPoints / totalCreditHours
    }
}
