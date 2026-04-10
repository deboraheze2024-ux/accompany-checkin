package com.accompany.checkin.data.repository

import com.accompany.checkin.data.local.dao.PhaseDao
import com.accompany.checkin.data.local.entity.PhaseEntity
import com.accompany.checkin.domain.model.Phase
import com.accompany.checkin.domain.model.PhaseStatus
import com.accompany.checkin.domain.repository.PhaseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PhaseRepositoryImpl @Inject constructor(
    private val phaseDao: PhaseDao
) : PhaseRepository {

    override fun getAllPhases(): Flow<List<Phase>> {
        return phaseDao.getAllPhases().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getCurrentPhase(): Flow<Phase?> {
        return phaseDao.getCurrentPhase().map { entity ->
            entity?.toDomain()
        }
    }

    override suspend fun getPhaseById(phaseId: Long): Phase? {
        return phaseDao.getPhaseById(phaseId)?.toDomain()
    }

    override suspend fun updatePhaseStatus(phaseId: Long, status: String) {
        val phase = phaseDao.getPhaseById(phaseId)
        if (phase != null) {
            phaseDao.updatePhase(phase.copy(status = status))
        }
    }

    override suspend fun initializeDefaultPhases() {
        val defaultPhases = listOf(
            PhaseEntity(
                name = "第一阶段：安全感建立",
                description = "恢复亲子关系基础，让孩子感受到无条件的接纳。重点是建立情感连接，减少批评和惩罚。",
                status = "IN_PROGRESS",
                sortOrder = 1,
                targetWeeks = 4,
                actions = "[\"每日晨间特别连接\",\"睡前5分钟专注陪伴\",\"零惩罚、零说教\",\"发现优点及时肯定\",\"情绪冲突时先接纳再处理\"]"
            ),
            PhaseEntity(
                name = "第二阶段：自信恢复",
                description = "通过正向反馈帮助孩子重建自信。关注孩子的小进步，使用描述式鼓励。",
                status = "PENDING",
                sortOrder = 2,
                targetWeeks = 8,
                actions = "[\"继续情感连接练习\",\"逐步增加自主选择机会\",\"鼓励尝试新事物\",\"记录并回顾进步点滴\",\"家庭会议每周一次\"]"
            ),
            PhaseEntity(
                name = "第三阶段：能力展现",
                description = "支持孩子独立面对挑战，巩固已建立的信心和亲子关系。",
                status = "PENDING",
                sortOrder = 3,
                targetWeeks = null,
                actions = "[\"放手让孩子做决定\",\"适时提供支持但不替代\",\"继续正向反馈\",\"保持家庭会议传统\",\"定期回顾成长历程\"]"
            )
        )
        phaseDao.insertPhases(defaultPhases)
    }

    private fun PhaseEntity.toDomain(): Phase {
        val actionsList = if (actions.isNullOrEmpty()) {
            emptyList()
        } else {
            try {
                val jsonArray = JSONArray(actions)
                (0 until jsonArray.length()).map { jsonArray.getString(it) }
            } catch (e: Exception) {
                emptyList()
            }
        }

        return Phase(
            id = id,
            name = name,
            description = description,
            status = PhaseStatus.fromString(status),
            sortOrder = sortOrder,
            startDate = startDate,
            targetWeeks = targetWeeks,
            actions = actionsList
        )
    }
}
