package com.accompany.checkin.data.local.dao

import androidx.room.*
import com.accompany.checkin.data.local.entity.PhaseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PhaseDao {
    @Query("SELECT * FROM phases ORDER BY sortOrder ASC")
    fun getAllPhases(): Flow<List<PhaseEntity>>

    @Query("SELECT * FROM phases WHERE status = 'IN_PROGRESS' LIMIT 1")
    fun getCurrentPhase(): Flow<PhaseEntity?>

    @Query("SELECT * FROM phases WHERE id = :phaseId")
    suspend fun getPhaseById(phaseId: Long): PhaseEntity?

    @Query("SELECT COUNT(*) FROM phases WHERE status = 'COMPLETED'")
    fun getCompletedPhaseCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM phases")
    fun getTotalPhaseCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhase(phase: PhaseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhases(phases: List<PhaseEntity>)

    @Update
    suspend fun updatePhase(phase: PhaseEntity)

    @Delete
    suspend fun deletePhase(phase: PhaseEntity)

    @Query("DELETE FROM phases")
    suspend fun deleteAllPhases()
}
