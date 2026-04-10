package com.accompany.checkin.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.accompany.checkin.domain.model.Checkin
import com.accompany.checkin.domain.model.Task
import com.accompany.checkin.domain.model.TaskGroup
import com.accompany.checkin.domain.repository.CheckinRepository
import com.accompany.checkin.domain.repository.TaskRepository
import com.accompany.checkin.util.DateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val selectedDate: String = DateUtils.today(),
    val tasksByGroup: Map<TaskGroup, List<TaskWithCheckin>> = emptyMap(),
    val completedCount: Int = 0,
    val totalCount: Int = 0,
    val coreCompletedCount: Int = 0,
    val coreTotalCount: Int = 0,
    val isLoading: Boolean = true
)

data class TaskWithCheckin(
    val task: Task,
    val checkin: Checkin?
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val taskRepository: TaskRepository,
    private val checkinRepository: CheckinRepository
) : ViewModel() {

    private val _selectedDate = MutableStateFlow(DateUtils.today())
    
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            combine(
                _selectedDate,
                taskRepository.getAllTasks(),
                checkinRepository.getCheckinsByDate(_selectedDate.value)
            ) { date, tasks, checkins ->
                val checkinMap = checkins.associateBy { it.taskId }
                
                val tasksWithCheckin = tasks.map { task ->
                    TaskWithCheckin(task, checkinMap[task.id])
                }
                
                val groupedTasks = tasksWithCheckin.groupBy { it.task.groupType }
                
                // Filter based on day of week for WEEKLY tasks
                val filteredGroupedTasks = groupedTasks.mapValues { (group, taskList) ->
                    if (group == TaskGroup.WEEKLY) {
                        // Only show weekly tasks on Sunday
                        if (DateUtils.isSunday(date)) taskList else emptyList()
                    } else if (group == TaskGroup.DAY) {
                        // Filter conditional tasks (like Tuesday/Thursday)
                        taskList
                    } else {
                        taskList
                    }
                }
                
                val completedCount = taskListOf(
                    checkins.count { it.isCompleted }
                ).sum()
                val totalCount = tasks.size
                val coreCompletedCount = tasks.count { 
                    it.priority == com.accompany.checkin.domain.model.TaskPriority.CORE && 
                    checkinMap[it.id]?.isCompleted == true 
                }
                val coreTotalCount = tasks.count { 
                    it.priority == com.accompany.checkin.domain.model.TaskPriority.CORE 
                }
                
                HomeUiState(
                    selectedDate = date,
                    tasksByGroup = filteredGroupedTasks,
                    completedCount = completedCount,
                    totalCount = totalCount,
                    coreCompletedCount = coreCompletedCount,
                    coreTotalCount = coreTotalCount,
                    isLoading = false
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    fun selectDate(date: String) {
        _selectedDate.value = date
        loadData()
    }

    fun previousDay() {
        _selectedDate.value = DateUtils.previousDay(_selectedDate.value)
        loadData()
    }

    fun nextDay() {
        if (_selectedDate.value != DateUtils.today()) {
            _selectedDate.value = DateUtils.nextDay(_selectedDate.value)
            loadData()
        }
    }

    fun toggleCheckin(taskId: Long) {
        viewModelScope.launch {
            checkinRepository.toggleCheckin(taskId, _selectedDate.value)
            loadData()
        }
    }
}
