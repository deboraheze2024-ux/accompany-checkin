package com.accompany.checkin.ui.screens.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.accompany.checkin.domain.repository.PhaseRepository
import com.accompany.checkin.domain.repository.TaskRepository
import com.accompany.checkin.service.ReminderScheduler
import com.accompany.checkin.util.Constants
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

data class SettingsUiState(
    val morningReminderEnabled: Boolean = false,
    val morningReminderTime: String = Constants.DEFAULT_MORNING_TIME,
    val eveningReminderEnabled: Boolean = false,
    val eveningReminderTime: String = Constants.DEFAULT_EVENING_TIME,
    val isLoading: Boolean = true
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val taskRepository: TaskRepository,
    private val phaseRepository: PhaseRepository,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        loadSettings()
        initializeDefaultData()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            context.dataStore.data.collect { preferences ->
                _uiState.update { it.copy(
                    morningReminderEnabled = preferences[MORNING_REMINDER_ENABLED] ?: false,
                    morningReminderTime = preferences[MORNING_REMINDER_TIME] ?: Constants.DEFAULT_MORNING_TIME,
                    eveningReminderEnabled = preferences[EVENING_REMINDER_ENABLED] ?: false,
                    eveningReminderTime = preferences[EVENING_REMINDER_TIME] ?: Constants.DEFAULT_EVENING_TIME,
                    isLoading = false
                )}
            }
        }
    }

    private fun initializeDefaultData() {
        viewModelScope.launch {
            taskRepository.initializeDefaultTasks()
            phaseRepository.initializeDefaultPhases()
        }
    }

    fun setMorningReminder(enabled: Boolean, time: String? = null) {
        viewModelScope.launch {
            val newTime = time ?: _uiState.value.morningReminderTime
            context.dataStore.edit { preferences ->
                preferences[MORNING_REMINDER_ENABLED] = enabled
                preferences[MORNING_REMINDER_TIME] = newTime
            }
            
            // Schedule or cancel the reminder
            if (enabled) {
                val (hour, minute) = parseTime(newTime)
                reminderScheduler.scheduleMorningReminder(hour, minute)
            } else {
                reminderScheduler.cancelMorningReminder()
            }
        }
    }

    fun setEveningReminder(enabled: Boolean, time: String? = null) {
        viewModelScope.launch {
            val newTime = time ?: _uiState.value.eveningReminderTime
            context.dataStore.edit { preferences ->
                preferences[EVENING_REMINDER_ENABLED] = enabled
                preferences[EVENING_REMINDER_TIME] = newTime
            }
            
            // Schedule or cancel the reminder
            if (enabled) {
                val (hour, minute) = parseTime(newTime)
                reminderScheduler.scheduleEveningReminder(hour, minute)
            } else {
                reminderScheduler.cancelEveningReminder()
            }
        }
    }

    private fun parseTime(timeStr: String): Pair<Int, Int> {
        val parts = timeStr.split(":")
        return Pair(
            parts.getOrNull(0)?.toIntOrNull() ?: 7,
            parts.getOrNull(1)?.toIntOrNull() ?: 30
        )
    }

    companion object {
        private val MORNING_REMINDER_ENABLED = booleanPreferencesKey(Constants.PREF_MORNING_REMINDER_ENABLED)
        private val MORNING_REMINDER_TIME = stringPreferencesKey(Constants.PREF_MORNING_REMINDER_TIME)
        private val EVENING_REMINDER_ENABLED = booleanPreferencesKey(Constants.PREF_EVENING_REMINDER_ENABLED)
        private val EVENING_REMINDER_TIME = stringPreferencesKey(Constants.PREF_EVENING_REMINDER_TIME)
    }
}
