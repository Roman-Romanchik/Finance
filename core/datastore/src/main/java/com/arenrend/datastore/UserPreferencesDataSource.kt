package com.arenrend.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.arenrend.domain.repository.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserPreferencesDataSource @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    private object Keys {
        val CURRENCY_SYMBOL = stringPreferencesKey("currency_symbol")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val FIRST_DAY_OF_MONTH = intPreferencesKey("first_day_of_month")
        val DEFAULT_CATEGORY_ID = longPreferencesKey("default_category_id")
    }

    val userSettings: Flow<UserSettings> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            UserSettings(
                currencySymbol = preferences[Keys.CURRENCY_SYMBOL] ?: "₽",
                darkTheme = preferences[Keys.DARK_THEME],
                firstDayOfMonth = (preferences[Keys.FIRST_DAY_OF_MONTH] ?: 1).coerceIn(1, 28),
                defaultCategoryId = preferences[Keys.DEFAULT_CATEGORY_ID]
            )
        }

    suspend fun setCurrencySymbol(symbol: String) {
        dataStore.edit { preferences ->
            preferences[Keys.CURRENCY_SYMBOL] = symbol
        }
    }

    suspend fun setDarkTheme(isDark: Boolean?) {
        dataStore.edit { preferences ->
            if (isDark == null) {
                preferences.remove(Keys.DARK_THEME)
            } else {
                preferences[Keys.DARK_THEME] = isDark
            }
        }
    }

    suspend fun setFirstDayOfMonth(day: Int) {
        dataStore.edit { preferences ->
            preferences[Keys.FIRST_DAY_OF_MONTH] = day.coerceIn(1, 28)
        }
    }

    suspend fun setDefaultCategoryId(categoryId: Long?) {
        dataStore.edit { preferences ->
            if (categoryId == null) {
                preferences.remove(Keys.DEFAULT_CATEGORY_ID)
            } else {
                preferences[Keys.DEFAULT_CATEGORY_ID] = categoryId
            }
        }
    }
}
