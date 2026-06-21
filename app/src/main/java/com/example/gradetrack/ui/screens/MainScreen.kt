package com.example.gradetrack.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.gradetrack.data.local.SessionManager
import com.example.gradetrack.data.repository.GradeTrackRepository
import com.example.gradetrack.ui.viewmodels.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

sealed class BottomBarScreen(val route: String, val title: String, val icon: ImageVector) {
    object Home : BottomBarScreen("home", "Home", Icons.Default.Home)
    object Courses : BottomBarScreen("courses", "Semesters", Icons.Default.List)
    object Gpa : BottomBarScreen("gpa", "GPA", Icons.Default.Calculate)
    object Profile : BottomBarScreen("profile", "Profile", Icons.Default.Person)
}

@Composable
fun MainScreen(
    rootNavController: NavHostController,
    repository: GradeTrackRepository,
    sessionManager: SessionManager
) {
    val bottomNavController = rememberNavController()

    val dashboardViewModel: DashboardViewModel = viewModel(factory = object : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T = DashboardViewModel(repository, sessionManager) as T
    })

    val gpaViewModel: GpaCalculatorViewModel = viewModel(factory = object : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T = GpaCalculatorViewModel(repository, sessionManager) as T
    })
    val semesterViewModel: SemesterViewModel = viewModel(factory = object : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T = SemesterViewModel(repository, sessionManager) as T
    })
    val profileViewModel: ProfileViewModel = viewModel(factory = object : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T = ProfileViewModel(repository, sessionManager) as T
    })
    val goalSettingViewModel: GoalSettingViewModel = viewModel(factory = object : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T = GoalSettingViewModel(repository, sessionManager) as T
    })

    Scaffold(
        bottomBar = {
            val items = listOf(
                BottomBarScreen.Home,
                BottomBarScreen.Courses,
                BottomBarScreen.Gpa,
                BottomBarScreen.Profile
            )
            val navBackStackEntry by bottomNavController.currentBackStackEntryAsState()
            val currentDestination = navBackStackEntry?.destination

            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                items.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = { Text(screen.title) },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                        onClick = {
                            bottomNavController.navigate(screen.route) {
                                popUpTo(bottomNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = bottomNavController,
            startDestination = BottomBarScreen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(BottomBarScreen.Home.route) {
                DashboardScreen(
                    dashboardViewModel = dashboardViewModel,
                    onNavigateToGoalSetting = { bottomNavController.navigate("goal_setting") }
                )
            }
            
            composable("goal_setting") {
                GoalSettingScreen(
                    viewModel = goalSettingViewModel,
                    onNavigateBack = { bottomNavController.popBackStack() }
                )
            }
            
            // Semester Flow
            composable(BottomBarScreen.Courses.route) {
                SemesterListScreen(
                    viewModel = semesterViewModel,
                    onNavigateToEditSemester = { semesterId ->
                        if (semesterId == null) {
                            bottomNavController.navigate("edit_semester")
                        } else {
                            bottomNavController.navigate("edit_semester?semesterId=$semesterId")
                        }
                    },
                    onNavigateToCourseList = { semesterId ->
                        bottomNavController.navigate("course_list/$semesterId")
                    }
                )
            }

            composable(
                route = "edit_semester?semesterId={semesterId}",
                arguments = listOf(navArgument("semesterId") { type = NavType.IntType; defaultValue = -1 })
            ) { backStackEntry ->
                val semesterId = backStackEntry.arguments?.getInt("semesterId") ?: -1
                val semesters by semesterViewModel.semesters.collectAsStateWithLifecycle()
                val semesterToEdit = if (semesterId != -1) semesters.find { it.semesterId == semesterId } else null
                
                EditSemesterScreen(
                    viewModel = semesterViewModel,
                    semesterToEdit = semesterToEdit,
                    onNavigateBack = { bottomNavController.popBackStack() }
                )
            }

            // Course Flow
            composable(
                route = "course_list/{semesterId}",
                arguments = listOf(navArgument("semesterId") { type = NavType.IntType })
            ) { backStackEntry ->
                val semesterId = backStackEntry.arguments?.getInt("semesterId") ?: 0
                val courseViewModel: CourseViewModel = viewModel(
                    key = "CourseVM_$semesterId",
                    factory = object : ViewModelProvider.Factory {
                        override fun <T : ViewModel> create(modelClass: Class<T>): T = CourseViewModel(repository, semesterId) as T
                    }
                )
                CourseListScreen(
                    viewModel = courseViewModel,
                    onNavigateBack = { bottomNavController.popBackStack() },
                    onNavigateToEditCourse = { courseId ->
                        if (courseId == null) {
                            bottomNavController.navigate("edit_course/$semesterId")
                        } else {
                            bottomNavController.navigate("edit_course/$semesterId?courseId=$courseId")
                        }
                    },
                    onNavigateToGradeEntry = { courseId ->
                        bottomNavController.navigate("grade_entry/$courseId")
                    }
                )
            }

            composable(
                route = "edit_course/{semesterId}?courseId={courseId}",
                arguments = listOf(
                    navArgument("semesterId") { type = NavType.IntType },
                    navArgument("courseId") { type = NavType.IntType; defaultValue = -1 }
                )
            ) { backStackEntry ->
                val semesterId = backStackEntry.arguments?.getInt("semesterId") ?: 0
                val courseId = backStackEntry.arguments?.getInt("courseId") ?: -1
                
                val courseViewModel: CourseViewModel = viewModel(
                    key = "CourseVM_$semesterId",
                    factory = object : ViewModelProvider.Factory {
                        override fun <T : ViewModel> create(modelClass: Class<T>): T = CourseViewModel(repository, semesterId) as T
                    }
                )
                
                val courses by courseViewModel.courses.collectAsStateWithLifecycle()
                val courseToEdit = if (courseId != -1) courses.find { it.courseId == courseId } else null

                EditCourseScreen(
                    viewModel = courseViewModel,
                    courseToEdit = courseToEdit,
                    onNavigateBack = { bottomNavController.popBackStack() }
                )
            }

            // Grade Entry Flow
            composable(
                route = "grade_entry/{courseId}",
                arguments = listOf(navArgument("courseId") { type = NavType.IntType })
            ) { backStackEntry ->
                val courseId = backStackEntry.arguments?.getInt("courseId") ?: 0
                val gradeEntryViewModel: GradeEntryViewModel = viewModel(
                    key = "GradeEntryVM_$courseId",
                    factory = object : ViewModelProvider.Factory {
                        override fun <T : ViewModel> create(modelClass: Class<T>): T = GradeEntryViewModel(repository, courseId) as T
                    }
                )
                GradeEntryScreen(
                    viewModel = gradeEntryViewModel,
                    onNavigateBack = { bottomNavController.popBackStack() },
                    onNavigateToEditCourse = { id ->
                        // We need the semesterId to navigate to edit_course
                        val course = runBlocking { 
                            val studentId = sessionManager.studentIdFlow.firstOrNull() ?: 1
                            repository.getAllCoursesForStudent(studentId).firstOrNull()?.find { it.courseId == id } 
                        }
                        course?.let {
                            bottomNavController.navigate("edit_course/${it.semesterId}?courseId=$id")
                        }
                    }
                )
            }

            composable(BottomBarScreen.Gpa.route) {
                GpaCalcScreen(gpaViewModel)
            }

            composable(BottomBarScreen.Profile.route) {
                ProfileScreen(
                    viewModel = profileViewModel,
                    onNavigateToEdit = { bottomNavController.navigate("edit_profile") },
                    onLogout = {
                        CoroutineScope(Dispatchers.IO).launch {
                            sessionManager.clearSession()
                        }
                        rootNavController.navigate("login") {
                            popUpTo(0)
                        }
                    }
                )
            }
            composable("edit_profile") {
                EditProfileScreen(
                    viewModel = profileViewModel,
                    onNavigateBack = { bottomNavController.popBackStack() }
                )
            }
        }
    }
}
