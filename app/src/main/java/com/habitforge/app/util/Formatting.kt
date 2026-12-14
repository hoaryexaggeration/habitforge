package com.habitforge.app.util

import java.util.concurrent.TimeUnit

object Formatting {
    fun streakText(millis: Long): String {
        val totalMinutes = TimeUnit.MILLISECONDS.toMinutes(millis)
        val days = TimeUnit.MINUTES.toDays(totalMinutes)
        val hours = TimeUnit.MINUTES.toHours(totalMinutes) % 24
        val minutes = totalMinutes % 60
        return when {
            days > 0 -> "$days d $hours h"
            hours > 0 -> "$hours h $minutes m"
            else -> "$minutes m"
        }
    }

    fun time(hour: Int, minute: Int): String =
        String.format("%02d:%02d", hour.coerceIn(0, 23), minute.coerceIn(0, 59))
}
