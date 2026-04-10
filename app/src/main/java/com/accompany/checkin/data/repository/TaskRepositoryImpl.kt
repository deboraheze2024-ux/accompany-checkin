package com.accompany.checkin.data.repository

import com.accompany.checkin.data.local.dao.TaskDao
import com.accompany.checkin.data.local.entity.TaskEntity
import com.accompany.checkin.domain.model.Task
import com.accompany.checkin.domain.model.TaskGroup
import com.accompany.checkin.domain.model.TaskPriority
import com.accompany.checkin.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskRepositoryImpl @Inject constructor(
    private val taskDao: TaskDao
) : TaskRepository {

    override fun getAllTasks(): Flow<List<Task>> {
        return taskDao.getAllActiveTasks().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getTasksByGroup(groupType: String): Flow<List<Task>> {
        return taskDao.getTasksByGroup(groupType).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getTaskById(taskId: Long): Task? {
        return taskDao.getTaskById(taskId)?.toDomain()
    }

    override suspend fun insertTask(task: Task): Long {
        return taskDao.insertTask(task.toEntity())
    }

    override suspend fun updateTask(task: Task) {
        taskDao.updateTask(task.toEntity())
    }

    override suspend fun deleteTask(task: Task) {
        taskDao.updateTask(task.toEntity().copy(isActive = false))
    }

    override suspend fun initializeDefaultTasks() {
        if (taskDao.getActiveTaskCount() == 0) {
            val defaultTasks = listOf(
                // 早晨任务
                TaskEntity(
                    name = "晨间特别连接（1分钟）",
                    description = "起床后蹲下来，眼神接触，说句暖的话。不催、不讲任务。",
                    groupType = "MORNING",
                    priority = "CORE",
                    sortOrder = 1
                ),
                TaskEntity(
                    name = "惯例表引导",
                    description = "指图问"下一步是什么"，不说"快点"。",
                    groupType = "MORNING",
                    priority = "CORE",
                    sortOrder = 2
                ),
                // 日间任务
                TaskEntity(
                    name = "特别时光（周二/周四）",
                    description = "孩子主导活动，手机放一边，30分钟全情陪伴。",
                    groupType = "DAY",
                    priority = "BONUS",
                    sortOrder = 3
                ),
                TaskEntity(
                    name = "描述式鼓励（至少1次）",
                    description = "看到具体行为就说出来，不说【真棒】，说【我注意到你……】",
                    groupType = "DAY",
                    priority = "CORE",
                    sortOrder = 4
                ),
                TaskEntity(
                    name = "情绪优先于任务",
                    description = "出现不配合时，先说【你看起来很烦】，等情绪稳了再谈事情。",
                    groupType = "DAY",
                    priority = "CORE",
                    sortOrder = 5
                ),
                // 晚间任务
                TaskEntity(
                    name = "睡前连接（5分钟）",
                    description = "躺在身边聊今天，只听不评价。",
                    groupType = "EVENING",
                    priority = "CORE",
                    sortOrder = 6
                ),
                TaskEntity(
                    name = "写入家庭会议册",
                    description = "今天遇到的矛盾或重复问题，记下来备用。",
                    groupType = "EVENING",
                    priority = "BONUS",
                    sortOrder = 7
                ),
                // 每周任务
                TaskEntity(
                    name = "家庭会议（15-30分钟）",
                    description = "致谢→问题→头脑风暴→定方案→计划娱乐→分享甜点。",
                    groupType = "WEEKLY",
                    priority = "CORE",
                    sortOrder = 8
                )
            )
            taskDao.insertTasks(defaultTasks)
        }
    }

    private fun TaskEntity.toDomain(): Task {
        return Task(
            id = id,
            name = name,
            description = description,
            groupType = TaskGroup.fromString(groupType),
            priority = TaskPriority.fromString(priority),
            isActive = isActive,
            sortOrder = sortOrder
        )
    }

    private fun Task.toEntity(): TaskEntity {
        return TaskEntity(
            id = id,
            name = name,
            description = description,
            groupType = groupType.name,
            priority = priority.name,
            isActive = isActive,
            sortOrder = sortOrder
        )
    }
}
