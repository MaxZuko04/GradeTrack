package com.example.gradetrack.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gradetrack.data.entity.Course
import com.example.gradetrack.data.local.SessionManager
import com.example.gradetrack.data.repository.GradeTrackRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*

data class DashboardUiState(
    val studentFirstName: String = "",
    val activeSemesterName: String = "",
    val activeSemesterYear: Int = 0,
    val currentGpa: Float = 0f,
    val cgpa: Float = 0f,
    val courseCount: Int = 0,
    val targetGpa: Float = 0f,
    val courses: List<Course> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModel(
    private val repository: GradeTrackRepository,
    sessionManager: SessionManager
) : ViewModel() {

    private val studentIdFlow = sessionManager.studentIdFlow.filterNotNull()

    val uiState: StateFlow<DashboardUiState> = studentIdFlow.flatMapLatest { studentId ->
        combine(
            repository.getStudentById(studentId),
            repository.getSemestersForStudent(studentId),
            repository.getAllCoursesForStudent(studentId)
        ) { student, semesters, allCourses ->
            val activeSemester = semesters.maxWithOrNull(compareBy({ it.year }, { it.semesterId }))
            val activeCourses = allCourses.filter { it.semesterId == activeSemester?.semesterId }
            
            val currentGpa = calculateGpa(activeCourses)
            val cgpa = calculateGpa(allCourses)
            
            // We need to fetch the goal for the active semester
            // Since we can't easily do nested flatMapLatest/combine here without more complexity,
            // let's assume we might need a separate flow or a different approach if Goal is critical.
            // For now, I'll use a placeholder or handle it by adding another combined flow if possible.
            
            DashboardUiState(
                studentFirstName = student?.name?.split(" ")?.firstOrNull() ?: "User",
                activeSemesterName = activeSemester?.semesterName ?: "N/A",
                activeSemesterYear = activeSemester?.year ?: 0,
                currentGpa = currentGpa,
                cgpa = cgpa,
                courseCount = activeCourses.size,
                courses = activeCourses
            )
        }.flatMapLatest { state ->
            // Now fetch the goal for the active semester if it exists
            val activeSemester = state.courses.firstOrNull()?.semesterId
            if (activeSemester != null) {
                repository.getGoalForSemester(studentId, activeSemester).map { goal ->
                    state.copy(targetGpa = goal?.targetGpa ?: 0f)
                }
            } else {
                flowOf(state)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, DashboardUiState())

    private fun calculateGpa(courses: List<Course>): Float {
        if (courses.isEmpty()) return 0f
        val totalPoints = courses.sumOf { (it.gradePoint * it.creditHours).toDouble() }
        val totalCredits = courses.sumOf { it.creditHours }
        return if (totalCredits == 0) 0f else (totalPoints / totalCredits).toFloat()
    }
}
