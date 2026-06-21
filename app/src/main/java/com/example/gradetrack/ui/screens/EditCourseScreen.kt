package com.example.gradetrack.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gradetrack.data.entity.Course
import com.example.gradetrack.ui.viewmodels.CourseViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditCourseScreen(
    viewModel: CourseViewModel,
    courseToEdit: Course?,
    onNavigateBack: () -> Unit
) {
    var name by remember { mutableStateOf(courseToEdit?.courseName ?: "") }
    var code by remember { mutableStateOf(courseToEdit?.courseCode ?: "") }
    var creditsStr by remember { mutableStateOf(courseToEdit?.creditHours?.toString() ?: "") }
    var grade by remember { mutableStateOf(courseToEdit?.grade ?: "") }
    var gradePointStr by remember { mutableStateOf(courseToEdit?.gradePoint?.toString() ?: "") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (courseToEdit == null) "Add course" else "Edit course", color = Color(0xFF1565C0)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Course name") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = code,
                onValueChange = { code = it },
                label = { Text("Course code") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = creditsStr,
                onValueChange = { creditsStr = it },
                label = { Text("Credit hours") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = grade,
                    onValueChange = { grade = it },
                    label = { Text("Grade") },
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = gradePointStr,
                    onValueChange = { gradePointStr = it },
                    label = { Text("Grade point") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    val credits = creditsStr.toIntOrNull() ?: 3
                    val gradePoint = gradePointStr.toFloatOrNull() ?: 0.0f
                    if (courseToEdit == null) {
                        viewModel.addCourse(name, code, credits, grade, gradePoint)
                    } else {
                        viewModel.updateCourse(
                            courseToEdit.copy(
                                courseName = name,
                                courseCode = code,
                                creditHours = credits,
                                grade = grade,
                                gradePoint = gradePoint
                            )
                        )
                    }
                    onNavigateBack()
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Save", fontSize = 16.sp)
            }

            if (courseToEdit != null) {
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedButton(
                    onClick = {
                        viewModel.deleteCourse(courseToEdit)
                        onNavigateBack()
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)
                ) {
                    Text("Delete course", fontSize = 16.sp)
                }
            }
        }
    }
}
