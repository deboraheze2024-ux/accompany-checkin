package com.accompany.checkin.domain.repository

import com.accompany.checkin.domain.model.Checkin
import com.accompany.checkin.domain.model.TaskWithCheckin
import kotlinx.coroutines.flow.Flow

interface CheckinRepository {
    fun getCheckinsByDate(date: String): Flow<List<Checkin>>
    fun getCheckinsBetweenDates(startDate: String, endDate: String): Flow<List<Checkin>>
    suspend fun getCheckin(taskId: Long, date: String): Checkin?
    suspend fun toggleCheckin(taskId: Long, date: String): Boolean
    suspend fun getStreak(): Int
    fun getDailyCompletionStats(startDate: String, endDate: String): Flow<List<Pair<String, Int>>>
}
