package com.arenrend.transactions.util

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

data class TransactionPeriod(
    val startTimestamp: Long,
    val endTimestamp: Long,
    val formattedRange: String
)

object TransactionsDateHelper {

    private val ruLocale = Locale.forLanguageTag("ru-RU")
    private val shortRangeFormatter = DateTimeFormatter.ofPattern("d MMM", ruLocale)
    private val dayHeaderFormatter = DateTimeFormatter.ofPattern("d MMMM", ruLocale)
    private val dayWithYearFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", ruLocale)
    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm", ruLocale)

    fun getPeriod(
        firstDayOfMonth: Int,
        monthOffset: Int,
        today: LocalDate = LocalDate.now(),
        zoneId: ZoneId = ZoneId.systemDefault()
    ): TransactionPeriod {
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

        return TransactionPeriod(
            startTimestamp = startTimestamp,
            endTimestamp = endTimestamp,
            formattedRange = formattedRange
        )
    }

    fun toLocalDate(timestamp: Long, zoneId: ZoneId = ZoneId.systemDefault()): LocalDate {
        return Instant.ofEpochMilli(timestamp).atZone(zoneId).toLocalDate()
    }

    fun formatDayHeader(date: LocalDate, today: LocalDate = LocalDate.now()): String {
        return when (date) {
            today -> "Сегодня"
            today.minusDays(1) -> "Вчера"
            else -> {
                if (date.year == today.year) {
                    date.format(dayHeaderFormatter)
                } else {
                    date.format(dayWithYearFormatter)
                }
            }
        }
    }

    fun formatTime(timestamp: Long, zoneId: ZoneId = ZoneId.systemDefault()): String {
        return Instant.ofEpochMilli(timestamp).atZone(zoneId).format(timeFormatter)
    }
}
