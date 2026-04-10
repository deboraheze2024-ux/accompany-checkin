package com.accompany.checkin.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "phases")
data class PhaseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val description: String? = null,
    val status: String = "PENDING",  // PENDING, IN_PROGRESS, COMPLETED
    val sortOrder: Int = 0,
    val startDate: String? = null,  // yyyy-MM-dd
    val targetWeeks: Int? = null,
    val actions: String? = null  // JSON格式的关键行动列表
)
