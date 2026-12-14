package com.habitforge.app.util

import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.temporal.TemporalAdjusters

object NextFire {
    fun forRecurrence(
        hourOfDay: Int?,
        dayOfWeek: Int?,
        defaultHour: Int,
        defaultMinute: Int,
        now: LocalDateTime,
    ): LocalDateTime {
        val hour = (hourOfDay ?: defaultHour).coerceIn(0, 23)
        val at = LocalTime.of(hour, defaultMinute.coerceIn(0, 59))
        return if (dayOfWeek != null) {
            val target = DayOfWeek.of(dayOfWeek.coerceIn(1, 7))
            var next = now.with(TemporalAdjusters.nextOrSame(target)).with(at)
            if (!next.isAfter(now)) {
                next = now.plusWeeks(1).with(TemporalAdjusters.nextOrSame(target)).with(at)
            }
            next
        } else {
            val next = now.toLocalDate().atTime(at)
            if (next.isAfter(now)) next else next.plusDays(1)
        }
    }

    fun forDaily(hourOfDay: Int, minute: Int, now: LocalDateTime): LocalDateTime =
        forRecurrence(hourOfDay, null, hourOfDay, minute, now)
}
