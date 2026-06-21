package com.example.gradetrack.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gradetrack.data.entity.Course
import com.example.gradetrack.ui.viewmodels.GpaCalculatorViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GpaCalcScreen(
    viewModel: GpaCalculatorViewModel
) {
    val allCourses by viewModel.allStudentCourses.collectAsStateWithLifecycle()
    val cgpa by viewModel.cumulativeGpa.collectAsStateWithLifecycle()

    val currentSemesterCourses = allCourses.filter { it.semesterId == allCourses.maxOfOrNull { c -> c.semesterId } ?: 0 }
    
    val semesterGpa = if (currentSemesterCourses.isEmpty()) 0f else {
        val points = currentSemesterCourses.sumOf { (it.gradePoint * it.creditHours).toDouble() }.toFloat()
        val credits = currentSemesterCourses.sumOf { it.creditHours }
        if (credits == 0) 0f else points / credits
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("GPA calculator & Progress", fontWeight = FontWeight.SemiBold, color = Color(0xFF1565C0)) })
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF1565C0))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(String.format("%.2f", semesterGpa), fontSize = 48.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("Semester GPA", color = Color.White.copy(alpha = 0.8f))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(String.format("%.2f", cgpa), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("CGPA", color = Color.Gray, fontSize = 12.sp)
                    }
                }
                Card(modifier = Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(currentSemesterCourses.sumOf { it.creditHours }.toString(), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("Credit hrs", color = Color.Gray, fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("Breakdown", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1565C0))
            Spacer(modifier = Modifier.height(8.dp))

            currentSemesterCourses.forEach { course ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(course.courseName)
                    Text(course.gradePoint.toString(), fontWeight = FontWeight.Bold, color = Color(0xFF1565C0))
                }
                Divider(color = Color.LightGray.copy(alpha = 0.5f))
            }

            Spacer(modifier = Modifier.height(24.dp))
            Text("Progress Report", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1565C0))
            Spacer(modifier = Modifier.height(8.dp))

            val groupedCourses = allCourses.groupBy { it.semesterId }
            groupedCourses.forEach { (semesterId, courses) ->
                Text("Semester ID: $semesterId", color = Color(0xFF1976D2), fontWeight = FontWeight.Medium, modifier = Modifier.padding(vertical = 8.dp))
                courses.forEach { course ->
                    val isPass = course.gradePoint > 0.0f
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(course.courseName, modifier = Modifier.weight(1f))
                        Text(course.grade, fontWeight = FontWeight.Bold, modifier = Modifier.padding(end = 16.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (isPass) Color(0xFFE8F5E9) else Color(0xFFFFEBEE))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(if (isPass) "Pass" else "Fail", color = if (isPass) Color(0xFF2E7D32) else Color(0xFFC62828), fontSize = 12.sp)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}