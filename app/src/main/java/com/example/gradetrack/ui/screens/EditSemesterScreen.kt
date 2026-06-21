package com.example.gradetrack.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gradetrack.data.entity.Semester
import com.example.gradetrack.ui.viewmodels.SemesterViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditSemesterScreen(
    viewModel: SemesterViewModel,
    semesterToEdit: Semester?,
    onNavigateBack: () -> Unit
) {
    var name by remember { mutableStateOf(semesterToEdit?.semesterName ?: "") }
    var yearStr by remember { mutableStateOf(semesterToEdit?.year?.toString() ?: "") }
    var status by remember { mutableStateOf("Active") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (semesterToEdit == null) "Add semester" else "Edit semester", color = Color(0xFF1565C0)) },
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
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Semester name") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = yearStr,
                onValueChange = { yearStr = it },
                label = { Text("Year") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = status,
                onValueChange = { status = it },
                label = { Text("Status") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    val year = yearStr.toIntOrNull() ?: 1
                    if (semesterToEdit == null) {
                        viewModel.addSemester(name, year)
                    } else {
                        viewModel.updateSemester(semesterToEdit.copy(semesterName = name, year = year))
                    }
                    onNavigateBack()
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Save", fontSize = 16.sp)
            }

            if (semesterToEdit != null) {
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedButton(
                    onClick = {
                        viewModel.deleteSemester(semesterToEdit)
                        onNavigateBack()
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)
                ) {
                    Text("Delete semester", fontSize = 16.sp)
                }
            }
        }
    }
}
