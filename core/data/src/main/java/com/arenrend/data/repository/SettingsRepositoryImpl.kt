package com.arenrend.data.repository

import com.arenrend.datastore.UserPreferencesDataSource
import com.arenrend.domain.repository.SettingsRepository
import com.arenrend.domain.repository.UserSettings
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SettingsRepositoryImpl @Inject constructor(
    private val preferencesDataSource: UserPreferencesDataSource
) : SettingsRepository {

    override fun observeSettings(): Flow<UserSettings> {
        return preferencesDataSource.userSettings
    }

    override suspend fun setCurrencySymbol(symbol: String) {
        preferencesDataSource.setCurrencySymbol(symbol)
    }

    override suspend fun setDarkTheme(isDark: Boolean?) {
        preferencesDataSource.setDarkTheme(isDark)
    }

    override suspend fun setFirstDayOfMonth(day: Int) {
        preferencesDataSource.setFirstDayOfMonth(day)
    }

    override suspend fun setDefaultCategoryId(categoryId: Long?) {
        preferencesDataSource.setDefaultCategoryId(categoryId)
    }
}
