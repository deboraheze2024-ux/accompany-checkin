package com.accompany.checkin.ui.screens.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.accompany.checkin.domain.model.DayCompletion
import com.accompany.checkin.domain.model.Statistics
import com.accompany.checkin.domain.repository.CheckinRepository
import com.accompany.checkin.util.DateUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class StatisticsUiState(
    val currentStreak: Int = 0,
    val weeklyCompletionRate: Float = 0f,
    val coreTaskCompletionRate: Float = 0f,
    val bonusTaskCompletionRate: Float = 0f,
    val monthlyHeatmap: List<DayCompletion> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class StatisticsViewModel @Inject constructor(
    private val checkinRepository: CheckinRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(StatisticsUiState())
    val uiState: StateFlow<StatisticsUiState> = _uiState.asStateFlow()

    init {
        loadStatistics()
    }

    private fun loadStatistics() {
        viewModelScope.launch {
            val streak = checkinRepository.getStreak()
            _uiState.update { it.copy(currentStreak = streak) }
        }

        viewModelScope.launch {
            val (weekStart, weekEnd) = DateUtils.getWeekRange()
            val (monthStart, monthEnd) = DateUtils.getMonthRange()

            checkinRepository.getDailyCompletionStats(monthStart, monthEnd).collect { dailyStats ->
                val monthlyData = dailyStats.map { (date, completed) ->
                    DayCompletion(
                        date = date,
                        completed = completed,
                        total = 8 // Default total tasks
                    )
                }

                // Calculate weekly completion rate
                val weeklyData = monthlyData.filter { 
                    it.date >= weekStart && it.date <= weekEnd 
                }
                val weeklyCompleted = weeklyData.sumOf { it.completed }
                val weeklyTotal = weeklyData.sumOf { it.total }
                val weeklyRate = if (weeklyTotal > 0) weeklyCompleted.toFloat() / weeklyTotal else 0f

                _uiState.update { it.copy(
                    weeklyCompletionRate = weeklyRate,
                    monthlyHeatmap = monthlyData,
                    isLoading = false
                )}
            }
        }
    }
}
