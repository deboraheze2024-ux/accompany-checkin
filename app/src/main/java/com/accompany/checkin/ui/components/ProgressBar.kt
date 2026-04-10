package com.accompany.checkin.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.accompany.checkin.ui.theme.*

@Composable
fun ProgressBar(
    completed: Int,
    total: Int,
    modifier: Modifier = Modifier,
    coreCompleted: Int = completed,
    coreTotal: Int = 0,
    showLabel: Boolean = true
) {
    val progress = if (total > 0) completed.toFloat() / total else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 300),
        label = "progress"
    )

    Column(modifier = modifier) {
        if (showLabel) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "今日进度",
                    style = MaterialTheme.typography.titleSmall,
                    color = OnSurfaceVariant
                )
                Text(
                    text = "$completed/$total",
                    style = MaterialTheme.typography.titleMedium,
                    color = OnSurface
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        // Main progress bar
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
        ) {
            val barHeight = size.height
            val barWidth = size.width
            val cornerRadius = CornerRadius(4.dp.toPx())

            // Background
            drawRoundRect(
                color = PendingColor,
                topLeft = Offset.Zero,
                size = Size(barWidth, barHeight),
                cornerRadius = cornerRadius
            )

            // Progress
            if (animatedProgress > 0) {
                drawRoundRect(
                    color = Primary,
                    topLeft = Offset.Zero,
                    size = Size(barWidth * animatedProgress, barHeight),
                    cornerRadius = cornerRadius
                )
            }
        }

        // Core task progress (if separate tracking needed)
        if (coreTotal > 0) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "核心任务",
                    style = MaterialTheme.typography.labelSmall,
                    color = CoreTaskColor
                )
                Text(
                    text = "$coreCompleted/$coreTotal",
                    style = MaterialTheme.typography.labelSmall,
                    color = OnSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
            ) {
                val barHeight = size.height
                val barWidth = size.width
                val cornerRadius = CornerRadius(2.dp.toPx())
                val coreProgress = coreCompleted.toFloat() / coreTotal

                drawRoundRect(
                    color = PendingColor,
                    topLeft = Offset.Zero,
                    size = Size(barWidth, barHeight),
                    cornerRadius = cornerRadius
                )
                drawRoundRect(
                    color = CoreTaskColor,
                    topLeft = Offset.Zero,
                    size = Size(barWidth * coreProgress, barHeight),
                    cornerRadius = cornerRadius
                )
            }
        }
    }
}
