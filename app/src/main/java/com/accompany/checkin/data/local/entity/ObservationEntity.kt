package com.accompany.checkin.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "observations",
    indices = [Index(value = ["observationDate"], unique = true)]
)
data class ObservationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val content: String,
    val observationDate: String,  // yyyy-MM-dd
    val createdAt: Long = System.currentTimeMillis()
)
