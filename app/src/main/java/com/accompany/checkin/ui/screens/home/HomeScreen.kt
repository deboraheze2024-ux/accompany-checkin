package com.accompany.checkin.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.accompany.checkin.domain.model.TaskGroup
import com.accompany.checkin.ui.components.ProgressBar
import com.accompany.checkin.ui.components.TaskCard
import com.accompany.checkin.ui.theme.*
import com.accompany.checkin.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToPhases: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { onNavigateToPhases() }
                    ) {
                        Text(
                            text = DateUtils.formatForDisplay(uiState.selectedDate),
                            style = MaterialTheme.typography.titleLarge
                        )
                        Icon(
                            imageVector = Icons.Default.Timeline,
                            contentDescription = "阶段计划",
                            tint = Primary,
                            modifier = Modifier.padding(start = 8.dp)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { viewModel.previousDay() }) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = "前一天")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.nextDay() },
                        enabled = uiState.selectedDate != DateUtils.today()
                    ) {
                        Icon(Icons.Default.ChevronRight, contentDescription = "后一天")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Background
                )
            )
        },
        containerColor = Background
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Progress section
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    ProgressBar(
                        completed = uiState.completedCount,
                        total = uiState.totalCount,
                        coreCompleted = uiState.coreCompletedCount,
                        coreTotal = uiState.coreTotalCount,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            // Task groups
            uiState.tasksByGroup.forEach { (group, tasks) ->
                if (tasks.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        TaskGroupHeader(group = group)
                    }
                    
                    items(tasks, key = { it.task.id }) { taskWithCheckin ->
                        TaskCard(
                            task = taskWithCheckin.task,
                            isCompleted = taskWithCheckin.checkin?.isCompleted == true,
                            onToggle = { viewModel.toggleCheckin(taskWithCheckin.task.id) }
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}

@Composable
private fun TaskGroupHeader(group: TaskGroup) {
    val emoji = when (group) {
        TaskGroup.MORNING -> "☀️"
        TaskGroup.DAY -> "🌤"
        TaskGroup.EVENING -> "🌙"
        TaskGroup.WEEKLY -> "📅"
    }
    
    Text(
        text = "$emoji  ${group.displayName}",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Medium,
        color = OnSurface,
        modifier = Modifier.padding(vertical = 8.dp)
    )
}
