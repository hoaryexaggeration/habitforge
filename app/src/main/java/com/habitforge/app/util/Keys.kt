package com.habitforge.app.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter

object Keys {
    const val EXTRA_TRIGGER_TYPE = "trigger_type"
    const val EXTRA_TRIGGER_ID = "trigger_id"
    const val EXTRA_TITLE = "title"
    const val EXTRA_BODY = "body"
    const val EXTRA_NOTIFICATION_ID = "notification_id"
    const val EXTRA_HABIT_ID = "habit_id"

    fun dayKey(date: LocalDate = LocalDate.now()): String =
        date.format(DateTimeFormatter.ISO_LOCAL_DATE)

    fun parseDayKey(key: String): LocalDate =
        LocalDate.parse(key, DateTimeFormatter.ISO_LOCAL_DATE)
}
