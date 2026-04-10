package com.accompany.checkin.data.local.dao

import androidx.room.*
import com.accompany.checkin.data.local.entity.CheckinEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CheckinDao {
    @Query("SELECT * FROM checkins WHERE checkinDate = :date")
    fun getCheckinsByDate(date: String): Flow<List<CheckinEntity>>

    @Query("SELECT * FROM checkins WHERE checkinDate BETWEEN :startDate AND :endDate ORDER BY checkinDate ASC")
    fun getCheckinsBetweenDates(startDate: String, endDate: String): Flow<List<CheckinEntity>>

    @Query("SELECT * FROM checkins WHERE taskId = :taskId AND checkinDate = :date LIMIT 1")
    suspend fun getCheckin(taskId: Long, date: String): CheckinEntity?

    @Query("SELECT COUNT(*) FROM checkins WHERE checkinDate = :date AND isCompleted = 1")
    fun getCompletedCountByDate(date: String): Flow<Int>

    @Query("""
        SELECT COUNT(*) FROM checkins c
        INNER JOIN tasks t ON c.taskId = t.id
        WHERE c.checkinDate = :date 
        AND c.isCompleted = 1 
        AND t.isActive = 1
    """)
    fun getCompletedTaskCountByDate(date: String): Flow<Int>

    @Query("""
        SELECT COUNT(*) FROM checkins c
        INNER JOIN tasks t ON c.taskId = t.id
        WHERE c.checkinDate = :date 
        AND t.isActive = 1
    """)
    fun getTotalTaskCountByDate(date: String): Flow<Int>

    @Query("""
        SELECT COUNT(*) FROM checkins c
        INNER JOIN tasks t ON c.taskId = t.id
        WHERE c.checkinDate = :date 
        AND c.isCompleted = 1 
        AND t.priority = 'CORE'
        AND t.isActive = 1
    """)
    fun getCompletedCoreCountByDate(date: String): Flow<Int>

    @Query("""
        SELECT COUNT(*) FROM checkins c
        INNER JOIN tasks t ON c.taskId = t.id
        WHERE c.checkinDate = :date 
        AND t.priority = 'CORE'
        AND t.isActive = 1
    """)
    fun getTotalCoreCountByDate(date: String): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCheckin(checkin: CheckinEntity): Long

    @Update
    suspend fun updateCheckin(checkin: CheckinEntity)

    @Query("DELETE FROM checkins WHERE checkinDate = :date")
    suspend fun deleteCheckinsByDate(date: String)

    @Query("DELETE FROM checkins")
    suspend fun deleteAllCheckins()

    // 连续打卡天数计算
    @Query("""
        SELECT checkinDate FROM checkins 
        WHERE isCompleted = 1 
        ORDER BY checkinDate DESC
    """)
    suspend fun getAllCompletedDates(): List<String>

    // 获取某日期范围内每天的完成情况
    @Query("""
        SELECT c.checkinDate, 
               COUNT(CASE WHEN c.isCompleted = 1 THEN 1 END) as completed,
               COUNT(t.id) as total
        FROM checkins c
        LEFT JOIN tasks t ON c.taskId = t.id AND t.isActive = 1
        WHERE c.checkinDate BETWEEN :startDate AND :endDate
        GROUP BY c.checkinDate
        ORDER BY c.checkinDate ASC
    """)
    fun getDailyCompletionStats(startDate: String, endDate: String): Flow<List<DailyStats>>
}

data class DailyStats(
    val checkinDate: String,
    val completed: Int,
    val total: Int
)
