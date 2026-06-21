package com.example.gradetrack.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gradetrack.data.entity.Assessment
import com.example.gradetrack.data.entity.Course
import com.example.gradetrack.data.repository.GradeTrackRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class GradeEntryViewModel(
    private val repository: GradeTrackRepository,
    private val courseId: Int
) : ViewModel() {

    val course: StateFlow<Course?> = repository.getAllCoursesForStudent(0) // This is just to get the flow, but we need filter
        .map { courses -> courses.find { it.courseId == courseId } }
        .stateIn(viewModelScope, SharingStarted.Lazily, null)

    val assessments: StateFlow<List<Assessment>> = repository.getAssessmentsForCourse(courseId)
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val overallGrade: StateFlow<Float> = assessments.map { list ->
        if (list.isEmpty()) 0f else list.sumOf { it.scorePercentage.toDouble() }.toFloat()
    }.stateIn(viewModelScope, SharingStarted.Lazily, 0f)

    fun addAssessment(title: String, score: Float) {
        viewModelScope.launch {
            repository.insertAssessment(
                Assessment(courseId = courseId, title = title, scorePercentage = score)
            )
        }
    }
}
