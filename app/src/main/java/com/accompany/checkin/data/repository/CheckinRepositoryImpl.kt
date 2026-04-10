package com.accompany.checkin.data.repository

import com.accompany.checkin.data.local.dao.CheckinDao
import com.accompany.checkin.data.local.dao.TaskDao
import com.accompany.checkin.data.local.entity.CheckinEntity
import com.accompany.checkin.domain.model.Checkin
import com.accompany.checkin.domain.repository.CheckinRepository
import com.accompany.checkin.util.DateUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CheckinRepositoryImpl @Inject constructor(
    private val checkinDao: CheckinDao,
    private val taskDao: TaskDao
) : CheckinRepository {

    override fun getCheckinsByDate(date: String): Flow<List<Checkin>> {
        return checkinDao.getCheckinsByDate(date).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getCheckinsBetweenDates(startDate: String, endDate: String): Flow<List<Checkin>> {
        return checkinDao.getCheckinsBetweenDates(startDate, endDate).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getCheckin(taskId: Long, date: String): Checkin? {
        return checkinDao.getCheckin(taskId, date)?.toDomain()
    }

    override suspend fun toggleCheckin(taskId: Long, date: String): Boolean {
        val existing = checkinDao.getCheckin(taskId, date)
        return if (existing != null) {
            val newStatus = !existing.isCompleted
            checkinDao.updateCheckin(
                existing.copy(
                    isCompleted = newStatus,
                    completedAt = if (newStatus) System.currentTimeMillis() else null
                )
            )
            newStatus
        } else {
            checkinDao.insertCheckin(
                CheckinEntity(
                    taskId = taskId,
                    checkinDate = date,
                    isCompleted = true,
                    completedAt = System.currentTimeMillis()
                )
            )
            true
        }
    }

    override suspend fun getStreak(): Int {
        val dates = checkinDao.getAllCompletedDates()
        if (dates.isEmpty()) return 0

        var streak = 0
        var currentDate = DateUtils.today()

        for (date in dates) {
            if (date == currentDate) {
                streak++
                currentDate = DateUtils.previousDay(currentDate)
            } else if (DateUtils.previousDay(currentDate) == date) {
                // 允许今天未打卡但昨天已完成的情况
                streak++
                currentDate = DateUtils.previousDay(currentDate)
            } else {
                break
            }
        }

        return streak
    }

    override fun getDailyCompletionStats(startDate: String, endDate: String): Flow<List<Pair<String, Int>>> {
        return checkinDao.getDailyCompletionStats(startDate, endDate).map { stats ->
            stats.map { Pair(it.checkinDate, it.completed) }
        }
    }

    private fun CheckinEntity.toDomain(): Checkin {
        return Checkin(
            id = id,
            taskId = taskId,
            checkinDate = checkinDate,
            isCompleted = isCompleted,
            completedAt = completedAt
        )
    }
}
