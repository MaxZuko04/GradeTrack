package com.example.gradetrack.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.gradetrack.data.local.SessionManager
import com.example.gradetrack.data.repository.GradeTrackRepository
import com.example.gradetrack.ui.screens.*
import com.example.gradetrack.ui.viewmodels.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch


sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Main : Screen("main_screen")
    object Admin : Screen("admin")
    object AdminDashboard : Screen("admin_dashboard")
}

@Composable
fun GradeTrackNavGraph(
    navController: NavHostController,
    repository: GradeTrackRepository,
    sessionManager: SessionManager,
    startDestination: String = Screen.Login.route
) {
    val authViewModel: AuthViewModel = viewModel(factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = AuthViewModel(repository, sessionManager) as T
    })



    NavHost(navController = navController, startDestination = startDestination) {
        composable(Screen.Login.route) {
            LoginScreen(
                viewModel = authViewModel,
                onNavigateToDashboard = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToAdminInjection = { navController.navigate(Screen.Admin.route) },
                onNavigateToAdminDashboard = { navController.navigate(Screen.AdminDashboard.route) }
            )
        }

        composable(Screen.Main.route) {
            MainScreen(
                rootNavController = navController,
                repository = repository,
                sessionManager = sessionManager
            )
        }
    }
}

