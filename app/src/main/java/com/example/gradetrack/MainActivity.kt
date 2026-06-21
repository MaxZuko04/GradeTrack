package com.example.gradetrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.example.gradetrack.data.local.GradeTrackDatabase
import com.example.gradetrack.data.local.SessionManager
import com.example.gradetrack.data.repository.GradeTrackRepository
import com.example.gradetrack.ui.navigation.GradeTrackNavGraph
import com.example.gradetrack.ui.theme.GradeTrackTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = GradeTrackDatabase.getDatabase(applicationContext)
        val repository = GradeTrackRepository()
        val sessionManager = SessionManager(applicationContext)

        setContent {
            GradeTrackTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val studentId by sessionManager.studentIdFlow.collectAsState(initial = null)

                    GradeTrackNavGraph(
                        navController = navController,
                        repository = repository,
                        sessionManager = sessionManager,
                        startDestination = if (studentId != null) "main_screen" else "login"
                    )
                }
            }
        }
    }
}