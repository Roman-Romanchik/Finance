package com.arenrend.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arenrend.domain.repository.SettingsRepository
import com.arenrend.domain.usecase.GetPeriodSummaryUseCase
import com.arenrend.analytics.util.AnalyticsPeriodHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class AnalyticsViewModel @Inject constructor(
    private val getPeriodSummaryUseCase: GetPeriodSummaryUseCase,
    settingsRepository: SettingsRepository
) : ViewModel() {

    private val monthOffset = MutableStateFlow(0)
    private val selectedCategoryId = MutableStateFlow<Long?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<AnalyticsUiState> = combine(
        settingsRepository.observeSettings(),
        monthOffset
    ) { settings, offset ->
        settings to offset
    }.flatMapLatest { [settings, offset] ->
        val period = AnalyticsPeriodHelper.getPeriod(
            firstDayOfMonth = settings.firstDayOfMonth,
            monthOffset = offset
        )

        combine(
            getPeriodSummaryUseCase(
                startTimestamp = period.startTimestamp,
                endTimestamp = period.endTimestamp
            ),
            selectedCategoryId
        ) { summary, selectedId ->
            val validSelectedId = selectedId?.takeIf { id ->
                summary.items.any { it.category.id == id }
            }

            AnalyticsUiState(
                isLoading = false,
                periodLabel = period.formattedRange,
                canGoNextPeriod = offset < 0,
                currencySymbol = settings.currencySymbol,
                summary = summary,
                selectedCategoryId = validSelectedId
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AnalyticsUiState()
    )

    fun onPreviousPeriod() {
        monthOffset.value -= 1
        selectedCategoryId.value = null
    }

    fun onNextPeriod() {
        if (monthOffset.value < 0) {
            monthOffset.value += 1
            selectedCategoryId.value = null
        }
    }

    fun onSelectCategory(categoryId: Long) {
        selectedCategoryId.value = if (selectedCategoryId.value == categoryId) null else categoryId
    }
}
