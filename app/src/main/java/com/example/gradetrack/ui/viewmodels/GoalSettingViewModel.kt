package com.example.gradetrack.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gradetrack.data.entity.Goal
import com.example.gradetrack.data.local.SessionManager
import com.example.gradetrack.data.repository.GradeTrackRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class GoalSettingUiState(
    val studentId: Int = 0,
    val activeSemesterId: Int = 0,
    val semesterName: String = "",
    val targetGpa: Float = 0f,
    val currentGpa: Float = 0f,
    val gap: Float = 0f,
    val progressPercentage: Float = 0f,
    val existingGoal: Goal? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class GoalSettingViewModel(
    private val repository: GradeTrackRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val studentIdFlow = sessionManager.studentIdFlow.filterNotNull()

    private val _operationSuccess = MutableSharedFlow<Boolean>()
    val operationSuccess = _operationSuccess.asSharedFlow()

    val uiState: StateFlow<GoalSettingUiState> = studentIdFlow.flatMapLatest { studentId ->
        combine(
            repository.getSemestersForStudent(studentId),
            repository.getAllCoursesForStudent(studentId)
        ) { semesters, allCourses ->
            val activeSemester = semesters.maxWithOrNull(compareBy({ it.year }, { it.semesterId }))
            val activeCourses = allCourses.filter { it.semesterId == activeSemester?.semesterId }
            
            val currentGpa = if (activeCourses.isEmpty()) 0f else {
                val totalPoints = activeCourses.sumOf { (it.gradePoint * it.creditHours).toDouble() }
                val totalCredits = activeCourses.sumOf { it.creditHours }
                if (totalCredits == 0) 0f else (totalPoints / totalCredits).toFloat()
            }

            Triple(studentId, activeSemester, currentGpa)
        }.flatMapLatest { (studentId, activeSemester, currentGpa) ->
            if (activeSemester != null) {
                repository.getGoalForSemester(studentId, activeSemester.semesterId).map { goal ->
                    val target = goal?.targetGpa ?: 0f
                    val gap = if (target > 0) target - currentGpa else 0f
                    val progress = if (target > 0) (currentGpa / target).coerceIn(0f, 1f) else 0f
                    
                    GoalSettingUiState(
                        studentId = studentId,
                        activeSemesterId = activeSemester.semesterId,
                        semesterName = activeSemester.semesterName,
                        targetGpa = target,
                        currentGpa = currentGpa,
                        gap = gap,
                        progressPercentage = progress,
                        existingGoal = goal
                    )
                }
            } else {
                flowOf(GoalSettingUiState())
            }
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, GoalSettingUiState())

    fun saveGoal(newGpa: Float) {
        val currentState = uiState.value
        if (currentState.activeSemesterId == 0) return

        viewModelScope.launch {
            repository.updateGoal(
                studentId = currentState.studentId,
                semesterId = currentState.activeSemesterId,
                targetGpa = newGpa
            )
            _operationSuccess.emit(true)
        }
    }
}
