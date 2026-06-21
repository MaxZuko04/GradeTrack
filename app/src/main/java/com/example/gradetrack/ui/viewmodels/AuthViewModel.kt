package com.example.gradetrack.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gradetrack.data.local.SessionManager
import com.example.gradetrack.data.repository.GradeTrackRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val studentId: Int) : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel(
    private val repository: GradeTrackRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            // Bypassing authentication logic as requested by user
            sessionManager.saveStudentId(1) // Default to first student (Roxane)
            _authState.value = AuthState.Success(1)
        }
    }

    fun resetAuthState() {
        _authState.value = AuthState.Idle
    }
}
