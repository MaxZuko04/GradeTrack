package com.example.gradetrack.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gradetrack.data.entity.Semester
import com.example.gradetrack.ui.viewmodels.SemesterViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SemesterListScreen(
    viewModel: SemesterViewModel,
    onNavigateToEditSemester: (Int?) -> Unit,
    onNavigateToCourseList: (Int) -> Unit
) {
    val semesters by viewModel.semesters.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Semesters", fontWeight = FontWeight.SemiBold, color = Color(0xFF1565C0)) }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { onNavigateToEditSemester(null) },
                containerColor = Color(0xFF1976D2),
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Semester")
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(semesters) { semester ->
                SemesterItemCard(
                    semester = semester,
                    onClick = { onNavigateToCourseList(semester.semesterId) },
                    onEditClick = { onNavigateToEditSemester(semester.semesterId) }
                )
            }
        }
    }
}

@Composable
fun SemesterItemCard(
    semester: Semester,
    onClick: () -> Unit,
    onEditClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = semester.semesterName,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1565C0)
                )
                Text(
                    text = "Year ${semester.year}",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
            IconButton(onClick = onEditClick) {
                Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Edit Semester", tint = Color.Gray)
            }
        }
    }
}
