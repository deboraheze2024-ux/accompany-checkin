package com.accompany.checkin.ui.screens.phases

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.accompany.checkin.domain.model.Phase
import com.accompany.checkin.domain.model.PhaseStatus
import com.accompany.checkin.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhasesScreen(
    onBack: () -> Unit,
    viewModel: PhasesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("阶段计划") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "返回")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Background)
            )
        },
        containerColor = Background
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                
                // Title
                Text(
                    text = "孩子的恢复之旅",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Medium
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Progress card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "恢复进度",
                                style = MaterialTheme.typography.titleSmall,
                                color = OnSurfaceVariant
                            )
                            Text(
                                text = "${uiState.completedCount}/${uiState.totalCount} 阶段",
                                style = MaterialTheme.typography.titleMedium,
                                color = Primary
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { 
                                if (uiState.totalCount > 0) 
                                    uiState.completedCount.toFloat() / uiState.totalCount 
                                else 0f 
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = CompletedColor,
                            trackColor = PendingColor
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
            }

            items(uiState.phases) { phase ->
                PhaseCard(
                    phase = phase,
                    isCurrentPhase = phase.status == PhaseStatus.IN_PROGRESS,
                    onExpand = { /* Handle expand */ }
                )
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                
                // Tip card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = SurfaceVariant.copy(alpha = 0.5f)
                    )
                ) {
                    Text(
                        text = "💡 每个阶段大约需要2-4周，请耐心陪伴孩子成长。如果进展顺利，可以提前进入下一阶段。",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
                
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}

@Composable
private fun PhaseCard(
    phase: Phase,
    isCurrentPhase: Boolean,
    onExpand: () -> Unit
) {
    var isExpanded by remember { mutableStateOf(isCurrentPhase) }

    val borderColor = when (phase.status) {
        PhaseStatus.COMPLETED -> PhaseCompleted
        PhaseStatus.IN_PROGRESS -> PhaseInProgress
        PhaseStatus.PENDING -> PhasePending
    }

    val statusIcon = when (phase.status) {
        PhaseStatus.COMPLETED -> Icons.Default.Check
        PhaseStatus.IN_PROGRESS -> null
        PhaseStatus.PENDING -> null
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCurrentPhase) Primary.copy(alpha = 0.05f) else Surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = if (isCurrentPhase) 2.dp else 1.dp,
                    color = borderColor,
                    shape = RoundedCornerShape(12.dp)
                )
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Status indicator
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(borderColor),
                    contentAlignment = Alignment.Center
                ) {
                    statusIcon?.let {
                        Icon(
                            imageVector = it,
                            contentDescription = null,
                            tint = OnPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = phase.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium,
                        color = if (phase.status == PhaseStatus.PENDING) OnSurfaceVariant else OnSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = when (phase.status) {
                            PhaseStatus.COMPLETED -> "已完成"
                            PhaseStatus.IN_PROGRESS -> "进行中"
                            PhaseStatus.PENDING -> "待开始"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = borderColor
                    )
                }

                Icon(
                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = if (isExpanded) "收起" else "展开",
                    tint = OnSurfaceVariant
                )
            }

            // Expanded content
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                ) {
                    phase.description?.let { desc ->
                        Text(
                            text = desc,
                            style = MaterialTheme.typography.bodyMedium,
                            color = OnSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    phase.targetWeeks?.let { weeks ->
                        Text(
                            text = "预计时长：$weeks 周",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    if (phase.actions.isNotEmpty()) {
                        Text(
                            text = "关键行动：",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        phase.actions.forEach { action ->
                            Row(
                                modifier = Modifier.padding(vertical = 4.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = "• ",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Primary
                                )
                                Text(
                                    text = action,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = OnSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
