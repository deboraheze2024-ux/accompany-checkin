package com.accompany.checkin.domain.model

data class Checkin(
    val id: Long = 0,
    val taskId: Long,
    val checkinDate: String,
    val isCompleted: Boolean = false,
    val completedAt: Long? = null
)

data class TaskWithCheckin(
    val task: Task,
    val checkin: Checkin?
)
