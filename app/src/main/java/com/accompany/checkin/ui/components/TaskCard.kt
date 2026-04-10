package com.accompany.checkin.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.accompany.checkin.domain.model.Task
import com.accompany.checkin.domain.model.TaskPriority
import com.accompany.checkin.ui.theme.*

@Composable
fun TaskCard(
    task: Task,
    isCompleted: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (isCompleted) Secondary.copy(alpha = 0.1f) else Surface,
        label = "background"
    )
    
    val borderColor = when {
        isCompleted -> CompletedColor
        task.priority == TaskPriority.CORE -> CoreTaskColor
        task.priority == TaskPriority.BONUS -> BonusTaskColor
        else -> BonusTaskColor.copy(alpha = 0.5f)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = if (isCompleted || task.priority == TaskPriority.CORE) 2.dp else 1.dp,
                    color = borderColor,
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Checkbox
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isCompleted) CompletedColor else Surface)
                    .border(
                        width = 2.dp,
                        color = if (isCompleted) CompletedColor else OnSurfaceVariant,
                        shape = RoundedCornerShape(6.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isCompleted) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "已完成",
                        tint = OnPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Task content
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.name,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (isCompleted) OnSurfaceVariant else OnSurface
                )
                task.description?.let { desc ->
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = desc,
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariant
                    )
                }
            }

            // Priority tag
            if (task.priority != TaskPriority.NORMAL) {
                Spacer(modifier = Modifier.width(8.dp))
                PriorityTag(priority = task.priority)
            }
        }
    }
}

@Composable
private fun PriorityTag(priority: TaskPriority) {
    val (backgroundColor, textColor, text) = when (priority) {
        TaskPriority.CORE -> Triple(CoreTaskColor.copy(alpha = 0.2f), CoreTaskColor, "核心")
        TaskPriority.BONUS -> Triple(BonusTaskColor, OnSurfaceVariant, "加分")
        TaskPriority.NORMAL -> Triple(SurfaceVariant, OnSurfaceVariant, "")
    }
    
    if (text.isNotEmpty()) {
        Surface(
            shape = RoundedCornerShape(4.dp),
            color = backgroundColor
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = textColor,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }
    }
}
