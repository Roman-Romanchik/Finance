package com.arenrend.analytics

import com.arenrend.domain.model.PeriodSummary

data class AnalyticsUiState(
    val isLoading: Boolean = true,
    val periodLabel: String = "",
    val canGoNextPeriod: Boolean = false,
    val currencySymbol: String = "₽",
    val summary: PeriodSummary = PeriodSummary.Empty,
    val selectedCategoryId: Long? = null
)
