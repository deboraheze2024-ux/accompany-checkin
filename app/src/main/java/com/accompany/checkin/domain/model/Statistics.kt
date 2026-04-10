package com.accompany.checkin.domain.model

data class Statistics(
    val currentStreak: Int = 0,           // 连续打卡天数
    val totalCompletedDays: Int = 0,       // 累计完成天数
    val weeklyCompletionRate: Float = 0f,  // 本周完成率
    val monthlyCompletionRate: Float = 0f,// 本月完成率
    val coreTaskCompletionRate: Float = 0f, // 核心任务完成率
    val bonusTaskCompletionRate: Float = 0f, // 加分任务完成率
    val monthlyHeatmap: List<DayCompletion> = emptyList()
)

data class DayCompletion(
    val date: String,
    val completed: Int,
    val total: Int,
    val coreCompleted: Int = 0,
    val coreTotal: Int = 0
) {
    val completionRate: Float
        get() = if (total > 0) completed.toFloat() / total else 0f

    val isFullCompletion: Boolean
        get() = total > 0 && completed >= total
}
