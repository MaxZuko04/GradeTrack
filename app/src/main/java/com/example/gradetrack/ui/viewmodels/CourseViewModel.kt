package com.example.gradetrack.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gradetrack.data.entity.Course
import com.example.gradetrack.data.repository.GradeTrackRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CourseViewModel(
    private val repository: GradeTrackRepository,
    private val semesterId: Int
) : ViewModel() {

    val courses: StateFlow<List<Course>> = repository.getCoursesForSemester(semesterId)
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun addCourse(name: String, code: String, credits: Int, grade: String, gradePoint: Float) {
        viewModelScope.launch {
            repository.insertCourse(
                Course(
                    semesterId = semesterId,
                    courseName = name,
                    courseCode = code,
                    creditHours = credits,
                    grade = grade,
                    gradePoint = gradePoint
                )
            )
        }
    }

    fun updateCourse(course: Course) {
        viewModelScope.launch {
            repository.updateCourse(course)
        }
    }

    fun deleteCourse(course: Course) {
        viewModelScope.launch {
            repository.deleteCourse(course)
        }
    }
}
