package com.example.gradetrack.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gradetrack.data.entity.Goal
import com.example.gradetrack.data.repository.GradeTrackRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GoalViewModel(
    private val repository: GradeTrackRepository,
    private val currentStudentId: Int,
    private val semesterId: Int
) : ViewModel() {

    val currentGoal: StateFlow<Goal?> = repository.getGoalForSemester(currentStudentId, semesterId)
        .stateIn(viewModelScope, SharingStarted.Lazily, null)

    fun setOrUpdateGoal(targetGpa: Float) {
        viewModelScope.launch {
            val existingGoal = currentGoal.value
            if (existingGoal != null) {
                repository.updateGoal(existingGoal.copy(targetGpa = targetGpa))
            } else {
                repository.insertGoal(
                    Goal(studentId = currentStudentId, semesterId = semesterId, targetGpa = targetGpa)
                )
            }
        }
    }
}
