package com.accompany.checkin.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "phrases")
data class PhraseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String? = null,      // 话术标题
    val content: String,            // 话术内容模板
    val example: String? = null,    // 使用示例
    val category: String,           // ENCOURAGE, EMOTION, ADULT_MISTAKE, CHILD_MISTAKE
    val source: String? = null,
    val sortOrder: Int = 0,
    val isActive: Boolean = true
)
