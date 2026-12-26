package com.arenrend.home.util

import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

data class FinancialPeriod(
    val startTimestamp: Long,
    val endTimestamp: Long,
    val formattedRange: String
)

object FinancialPeriodHelper {

    private val shortDateFormatter = DateTimeFormatter.ofPattern("d MMM", Locale.forLanguageTag("ru-RU"))

    fun getCurrentPeriod(
        firstDayOfMonth: Int,
        today: LocalDate = LocalDate.now(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): FinancialPeriod {
        val safeFirstDay = firstDayOfMonth.coerceIn(1, 28)

        val startDate = if (today.dayOfMonth >= safeFirstDay) {
            today.withDayOfMonth(safeFirstDay)
        } else {
            today.minusMonths(1).withDayOfMonth(safeFirstDay)
        }

        val endDate = startDate.plusMonths(1).minusDays(1)

        val startTimestamp = startDate
            .atStartOfDay(zoneId)
            .toInstant()
            .toEpochMilli()

        val endTimestamp = endDate
            .plusDays(1)
            .atStartOfDay(zoneId)
            .toInstant()
            .toEpochMilli() - 1L

        val formattedRange = "${startDate.format(shortDateFormatter)} — ${endDate.format(shortDateFormatter)}"

        return FinancialPeriod(
            startTimestamp = startTimestamp,
            endTimestamp = endTimestamp,
            formattedRange = formattedRange
        )
    }
}
