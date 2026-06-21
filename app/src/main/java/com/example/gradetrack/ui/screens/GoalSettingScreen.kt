package com.example.gradetrack.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gradetrack.ui.viewmodels.GoalSettingViewModel
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoalSettingScreen(
    viewModel: GoalSettingViewModel,
    onNavigateBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    var targetGpaInput by remember(uiState.targetGpa) { 
        mutableStateOf(if (uiState.targetGpa > 0) uiState.targetGpa.toString() else "") 
    }

    LaunchedEffect(Unit) {
        viewModel.operationSuccess.collect { success ->
            if (success) {
                onNavigateBack()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Goal setting", fontWeight = FontWeight.SemiBold, color = Color(0xFF1565C0)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Main Target Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1976D2))
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = String.format(Locale.getDefault(), "%.2f", uiState.targetGpa),
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Target GPA - ${uiState.semesterName}",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Stats Rows
            GoalStatRow(
                label = "Current GPA",
                value = String.format(Locale.getDefault(), "%.2f", uiState.currentGpa)
            )
            Spacer(modifier = Modifier.height(12.dp))
            GoalStatRow(
                label = "Gap",
                value = if (uiState.gap > 0) String.format(Locale.getDefault(), "+%.2f needed", uiState.gap) else "Goal reached!",
                valueColor = if (uiState.gap > 0) Color(0xFFD32F2F) else Color(0xFF388E3C)
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Progress Section
            val progress = uiState.progressPercentage
            val progressLabel = "${(progress * 100).toInt()}% of the way there"
            
            Text(text = "Overall progress", fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color.Gray)
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp),
                color = Color(0xFF1976D2),
                trackColor = Color(0xFFE3F2FD),
                strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = progressLabel, fontSize = 12.sp, color = Color.Gray)

            Spacer(modifier = Modifier.height(40.dp))

            // Input Section
            OutlinedTextField(
                value = targetGpaInput,
                onValueChange = { targetGpaInput = it },
                label = { Text("Update target GPA") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    val newTarget = targetGpaInput.toFloatOrNull() ?: 0f
                    viewModel.saveGoal(newTarget)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2))
            ) {
                Text("Set goal", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun GoalStatRow(label: String, value: String, valueColor: Color = Color.Black) {
    Card(
        modifier = Modifier.fillMaxWidth(),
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
            Text(text = label, fontWeight = FontWeight.Medium, color = Color.Gray)
            Text(text = value, fontWeight = FontWeight.Bold, color = valueColor)
        }
    }
}
