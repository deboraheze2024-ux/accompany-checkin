package com.accompany.checkin.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.accompany.checkin.util.Constants
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    fun scheduleMorningReminder(hour: Int, minute: Int) {
        scheduleReminder(
            type = AlarmReceiver.TYPE_MORNING,
            hour = hour,
            minute = minute,
            requestCode = Constants.MORNING_ALARM_REQUEST_CODE
        )
    }

    fun scheduleEveningReminder(hour: Int, minute: Int) {
        scheduleReminder(
            type = AlarmReceiver.TYPE_EVENING,
            hour = hour,
            minute = minute,
            requestCode = Constants.EVENING_ALARM_REQUEST_CODE
        )
    }

    fun cancelMorningReminder() {
        cancelReminder(Constants.MORNING_ALARM_REQUEST_CODE, AlarmReceiver.TYPE_MORNING)
    }

    fun cancelEveningReminder() {
        cancelReminder(Constants.EVENING_ALARM_REQUEST_CODE, AlarmReceiver.TYPE_EVENING)
    }

    /**
     * Reschedule all reminders based on saved preferences.
     * Called after device boot or app update.
     */
    fun scheduleAllReminders() {
        runBlocking {
            try {
                // Get DataStore preferences
                val prefs = context.dataStore.data.first()
                
                // Morning reminder
                val morningEnabled = prefs[booleanPreferencesKey(Constants.PREF_MORNING_REMINDER_ENABLED)] ?: false
                if (morningEnabled) {
                    val time = prefs[stringPreferencesKey(Constants.PREF_MORNING_REMINDER_TIME)] ?: Constants.DEFAULT_MORNING_TIME
                    val (hour, minute) = parseTime(time)
                    scheduleMorningReminder(hour, minute)
                }
                
                // Evening reminder
                val eveningEnabled = prefs[booleanPreferencesKey(Constants.PREF_EVENING_REMINDER_ENABLED)] ?: false
                if (eveningEnabled) {
                    val time = prefs[stringPreferencesKey(Constants.PREF_EVENING_REMINDER_TIME)] ?: Constants.DEFAULT_EVENING_TIME
                    val (hour, minute) = parseTime(time)
                    scheduleEveningReminder(hour, minute)
                }
            } catch (e: Exception) {
                // If DataStore read fails, use defaults
                val morningEnabled = context.getSharedPreferences("settings_backup", Context.MODE_PRIVATE)
                    .getBoolean(Constants.PREF_MORNING_REMINDER_ENABLED, false)
                val eveningEnabled = context.getSharedPreferences("settings_backup", Context.MODE_PRIVATE)
                    .getBoolean(Constants.PREF_EVENING_REMINDER_ENABLED, false)
                
                if (morningEnabled) {
                    val (hour, minute) = parseTime(Constants.DEFAULT_MORNING_TIME)
                    scheduleMorningReminder(hour, minute)
                }
                if (eveningEnabled) {
                    val (hour, minute) = parseTime(Constants.DEFAULT_EVENING_TIME)
                    scheduleEveningReminder(hour, minute)
                }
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

    private fun scheduleReminder(
        type: String,
        hour: Int,
        minute: Int,
        requestCode: Int
    ) {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra(AlarmReceiver.EXTRA_NOTIFICATION_TYPE, type)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val calendar = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.HOUR_OF_DAY, hour)
            set(java.util.Calendar.MINUTE, minute)
            set(java.util.Calendar.SECOND, 0)
            
            // If time already passed today, schedule for tomorrow
            if (timeInMillis <= System.currentTimeMillis()) {
                add(java.util.Calendar.DAY_OF_YEAR, 1)
            }
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        } else {
            alarmManager.setExact(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
        }
    }

    private fun cancelReminder(requestCode: Int, type: String) {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra(AlarmReceiver.EXTRA_NOTIFICATION_TYPE, type)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_NO_CREATE
        )

        pendingIntent?.let {
            alarmManager.cancel(it)
            it.cancel()
        }
    }
}

// Extension to access DataStore
private val Context.dataStore: androidx.datastore.core.DataStore<androidx.datastore.preferences.core.Preferences>
    by androidx.datastore.preferences.core.preferencesDataStore(name = "settings")
