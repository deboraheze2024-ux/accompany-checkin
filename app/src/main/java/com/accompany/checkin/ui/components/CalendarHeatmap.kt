package com.accompany.checkin.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.accompany.checkin.domain.model.DayCompletion
import com.accompany.checkin.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun CalendarHeatmap(
    monthlyData: List<DayCompletion>,
    onDayClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var currentMonth by remember { mutableStateOf(getCurrentMonth()) }
    val monthData = remember(monthlyData, currentMonth) {
        monthlyData.filter { it.date.startsWith(currentMonth) }
    }

    Column(modifier = modifier) {
        // Month selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { currentMonth = previousMonth(currentMonth) }) {
                Icon(Icons.Default.ChevronLeft, contentDescription = "上个月")
            }
            Text(
                text = currentMonth,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium
            )
            IconButton(
                onClick = { currentMonth = nextMonth(currentMonth) },
                enabled = currentMonth < getCurrentMonth()
            ) {
                Icon(Icons.Default.ChevronRight, contentDescription = "下个月")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Day of week headers
        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("一", "二", "三", "四", "五", "六", "日").forEachIndexed { index, day ->
                Text(
                    text = day,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (index >= 5) Primary else OnSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Calendar grid
        val calendar = getMonthCalendar(currentMonth)
        val weeks = calendar.chunked(7)

        weeks.forEach { week ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp)
            ) {
                week.forEach { dayInfo ->
                    val isCurrentMonth = dayInfo.second
                    val date = dayInfo.first
                    val completion = monthData.find { it.date == date }
                    
                    DayCell(
                        day = if (isCurrentMonth && date != null) {
                            date.split("-").last().toIntOrNull() ?: 0
                        } else 0,
                        isCurrentMonth = isCurrentMonth,
                        completion = completion,
                        isSunday = dayInfo.third,
                        onClick = { date?.let { onDayClick(it) } },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Legend
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            LegendItem(color = PendingColor, label = "未打卡")
            Spacer(modifier = Modifier.width(16.dp))
            LegendItem(color = Primary.copy(alpha = 0.4f), label = "部分完成")
            Spacer(modifier = Modifier.width(16.dp))
            LegendItem(color = CompletedColor, label = "全部完成")
        }
    }
}

@Composable
private fun DayCell(
    day: Int,
    isCurrentMonth: Boolean,
    completion: DayCompletion?,
    isSunday: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = when {
        completion == null || !isCurrentMonth -> Color.Transparent
        completion.completionRate >= 1f -> CompletedColor
        completion.completionRate > 0f -> Primary.copy(alpha = 0.3f + completion.completionRate * 0.4f)
        else -> PendingColor
    }

    val textColor = when {
        !isCurrentMonth -> Color.Transparent
        completion?.completionRate ?: 0f >= 1f -> OnPrimary
        isSunday -> Primary
        else -> OnSurface
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(2.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(backgroundColor)
            .then(if (isCurrentMonth && day > 0) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center
    ) {
        if (isCurrentMonth && day > 0) {
            Text(
                text = day.toString(),
                style = MaterialTheme.typography.labelSmall,
                color = textColor
            )
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = OnSurfaceVariant
        )
    }
}

private fun getCurrentMonth(): String {
    val sdf = SimpleDateFormat("yyyy-MM", Locale.getDefault())
    return sdf.format(Date())
}

private fun previousMonth(month: String): String {
    val sdf = SimpleDateFormat("yyyy-MM", Locale.getDefault())
    val date = sdf.parse(month) ?: return month
    val calendar = Calendar.getInstance()
    calendar.time = date
    calendar.add(Calendar.MONTH, -1)
    return sdf.format(calendar.time)
}

private fun nextMonth(month: String): String {
    val sdf = SimpleDateFormat("yyyy-MM", Locale.getDefault())
    val date = sdf.parse(month) ?: return month
    val calendar = Calendar.getInstance()
    calendar.time = date
    calendar.add(Calendar.MONTH, 1)
    return sdf.format(calendar.time)
}

private fun getMonthCalendar(month: String): List<Triple<String?, Boolean, Boolean>> {
    val sdf = SimpleDateFormat("yyyy-MM", Locale.getDefault())
    val date = sdf.parse(month) ?: return emptyList()
    val calendar = Calendar.getInstance()
    calendar.time = date
    calendar.set(Calendar.DAY_OF_MONTH, 1)
    
    val result = mutableListOf<Triple<String?, Boolean, Boolean>>()
    
    // Add empty cells for days before the first day of month
    val firstDayOfWeek = calendar.get(Calendar.DAY_OF_WEEK) - 1 // 0 = Monday
    repeat(firstDayOfWeek) {
        result.add(Triple(null, false, false))
    }
    
    val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
    for (day in 1..daysInMonth) {
        calendar.set(Calendar.DAY_OF_MONTH, day)
        val dateStr = sdf.format(calendar.time)
        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
        val isSunday = dayOfWeek == Calendar.SUNDAY
        result.add(Triple(dateStr, true, isSunday))
    }
    
    // Fill remaining cells
    while (result.size % 7 != 0) {
        result.add(Triple(null, false, false))
    }
    
    return result
}
