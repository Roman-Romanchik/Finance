package com.arenrend.analytics.util

import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

data class AnalyticsPeriod(
    val startTimestamp: Long,
    val endTimestamp: Long,
    val formattedRange: String
)

object AnalyticsPeriodHelper {

    private val shortRangeFormatter = DateTimeFormatter.ofPattern("d MMM", Locale.forLanguageTag("ru-RU"))

    fun getPeriod(
        firstDayOfMonth: Int,
        monthOffset: Int,
        today: LocalDate = LocalDate.now(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): AnalyticsPeriod {
        val safeFirstDay = firstDayOfMonth.coerceIn(1, 28)

        val currentStart = if (today.dayOfMonth >= safeFirstDay) {
            today.withDayOfMonth(safeFirstDay)
        } else {
            today.minusMonths(1).withDayOfMonth(safeFirstDay)
        }

        val targetStart = currentStart.plusMonths(monthOffset.toLong())
        val targetEnd = targetStart.plusMonths(1).minusDays(1)

        val startTimestamp = targetStart
            .atStartOfDay(zoneId)
            .toInstant()
            .toEpochMilli()

        val endTimestamp = targetEnd
            .plusDays(1)
            .atStartOfDay(zoneId)
            .toInstant()
            .toEpochMilli() - 1L

        val formattedRange = "${targetStart.format(shortRangeFormatter)} — ${targetEnd.format(shortRangeFormatter)}"

        return AnalyticsPeriod(
            startTimestamp = startTimestamp,
            endTimestamp = endTimestamp,
            formattedRange = formattedRange
        )
    }
}
