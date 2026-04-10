package com.accompany.checkin.domain.model

data class Task(
    val id: Long = 0,
    val name: String,
    val description: String? = null,
    val groupType: TaskGroup,
    val priority: TaskPriority = TaskPriority.NORMAL,
    val isActive: Boolean = true,
    val sortOrder: Int = 0
)

enum class TaskGroup(val displayName: String) {
    MORNING("早晨"),
    DAY("日间"),
    EVENING("晚间"),
    WEEKLY("每周");

    companion object {
        fun fromString(value: String): TaskGroup {
            return entries.find { it.name == value } ?: DAY
        }
    }
}

enum class TaskPriority(val displayName: String) {
    CORE("核心"),
    NORMAL("普通"),
    BONUS("加分");

    companion object {
        fun fromString(value: String): TaskPriority {
            return entries.find { it.name == value } ?: NORMAL
        }
    }
}
