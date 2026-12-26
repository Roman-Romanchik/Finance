package com.arenrend.domain.repository

import kotlinx.coroutines.flow.Flow

data class UserSettings(
    val currencySymbol: String = "₽",
    val darkTheme: Boolean? = null,        // null — следовать системной теме
    val firstDayOfMonth: Int = 1,          // От 1 до 28 (расчет периода "от зарплаты до зарплаты")
    val defaultCategoryId: Long? = null    // Категория, выбранная по умолчанию при быстром вводе
)

interface SettingsRepository {
    fun observeSettings(): Flow<UserSettings>
    suspend fun setCurrencySymbol(symbol: String)
    suspend fun setDarkTheme(isDark: Boolean?)
    suspend fun setFirstDayOfMonth(day: Int)
    suspend fun setDefaultCategoryId(categoryId: Long?)
}
