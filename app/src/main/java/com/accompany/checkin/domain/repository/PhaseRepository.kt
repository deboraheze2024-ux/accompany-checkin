package com.accompany.checkin.domain.repository

import com.accompany.checkin.domain.model.Phase
import kotlinx.coroutines.flow.Flow

interface PhaseRepository {
    fun getAllPhases(): Flow<List<Phase>>
    fun getCurrentPhase(): Flow<Phase?>
    suspend fun getPhaseById(phaseId: Long): Phase?
    suspend fun updatePhaseStatus(phaseId: Long, status: String)
    suspend fun initializeDefaultPhases()
}
