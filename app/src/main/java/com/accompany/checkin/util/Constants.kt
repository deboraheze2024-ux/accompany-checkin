package com.accompany.checkin.util

object Constants {
    // Notification Channel
    const val NOTIFICATION_CHANNEL_ID = "accompany_reminder"
    const val NOTIFICATION_CHANNEL_NAME = "打卡提醒"

    // Preferences Keys
    const val PREF_MORNING_REMINDER_ENABLED = "morning_reminder_enabled"
    const val PREF_MORNING_REMINDER_TIME = "morning_reminder_time"
    const val PREF_EVENING_REMINDER_ENABLED = "evening_reminder_enabled"
    const val PREF_EVENING_REMINDER_TIME = "evening_reminder_time"
    const val PREF_FIRST_LAUNCH = "first_launch"

    // Default Times
    const val DEFAULT_MORNING_TIME = "07:30"
    const val DEFAULT_EVENING_TIME = "21:00"

    // Request Codes
    const val MORNING_ALARM_REQUEST_CODE = 1001
    const val EVENING_ALARM_REQUEST_CODE = 1002
}
