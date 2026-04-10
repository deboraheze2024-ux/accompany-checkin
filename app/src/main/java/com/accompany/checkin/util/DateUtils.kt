package com.accompany.checkin.util

import java.text.SimpleDateFormat
import java.util.*

object DateUtils {
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val displayFormat = SimpleDateFormat("yyyy年M月d日 E", Locale.getDefault())
    private val monthFormat = SimpleDateFormat("yyyy-MM", Locale.getDefault())

    fun today(): String {
        return dateFormat.format(Date())
    }

    fun formatForDisplay(date: String): String {
        return try {
            val parsed = dateFormat.parse(date)
            parsed?.let { displayFormat.format(it) } ?: date
        } catch (e: Exception) {
            date
        }
    }

    fun formatMonth(date: String): String {
        return try {
            val parsed = dateFormat.parse(date)
            parsed?.let { monthFormat.format(it) } ?: ""
        } catch (e: Exception) {
            ""
        }
    }

    fun previousDay(date: String): String {
        return try {
            val parsed = dateFormat.parse(date)
            parsed?.let {
                val calendar = Calendar.getInstance()
                calendar.time = it
                calendar.add(Calendar.DAY_OF_MONTH, -1)
                dateFormat.format(calendar.time)
            } ?: date
        } catch (e: Exception) {
            date
        }
    }

    fun nextDay(date: String): String {
        return try {
            val parsed = dateFormat.parse(date)
            parsed?.let {
                val calendar = Calendar.getInstance()
                calendar.time = it
                calendar.add(Calendar.DAY_OF_MONTH, 1)
                dateFormat.format(calendar.time)
            } ?: date
        } catch (e: Exception) {
            date
        }
    }

    fun getDateRange(days: Int): Pair<String, String> {
        val endDate = today()
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_MONTH, -(days - 1))
        val startDate = dateFormat.format(calendar.time)
        return Pair(startDate, endDate)
    }

    fun getWeekRange(): Pair<String, String> {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_WEEK, calendar.firstDayOfWeek)
        val startDate = dateFormat.format(calendar.time)
        val endDate = today()
        return Pair(startDate, endDate)
    }

    fun getMonthRange(): Pair<String, String> {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        val startDate = dateFormat.format(calendar.time)
        val endDate = today()
        return Pair(startDate, endDate)
    }

    fun isToday(date: String): Boolean {
        return date == today()
    }

    fun getDayOfWeek(date: String): Int {
        return try {
            val parsed = dateFormat.parse(date)
            parsed?.let {
                val calendar = Calendar.getInstance()
                calendar.time = it
                calendar.get(Calendar.DAY_OF_WEEK)
            } ?: 1
        } catch (e: Exception) {
            1
        }
    }

    fun isSunday(date: String): Boolean {
        return getDayOfWeek(date) == Calendar.SUNDAY
    }
}
