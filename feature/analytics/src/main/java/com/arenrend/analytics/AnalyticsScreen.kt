package com.arenrend.analytics

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.arenrend.designsystem.component.CategoryIconMapper
import com.arenrend.designsystem.component.FinanceCard
import com.arenrend.designsystem.component.FinanceScaffold
import com.arenrend.designsystem.component.FinanceTopBar
import com.arenrend.designsystem.component.MoneyText
import com.arenrend.designsystem.theme.FinanceTheme
import com.arenrend.domain.model.CategorySpending
import com.arenrend.analytics.component.SpendingDonutChart
import kotlin.math.roundToInt

@Composable
fun AnalyticsScreen(
    viewModel: AnalyticsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    FinanceScaffold(
        topBar = {
            FinanceTopBar(title = "Аналитика")
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(
                start = FinanceTheme.spacing.medium,
                end = FinanceTheme.spacing.medium,
                top = FinanceTheme.spacing.small,
                bottom = FinanceTheme.spacing.large
            ),
            verticalArrangement = Arrangement.spacedBy(FinanceTheme.spacing.medium)
        ) {
            // 1. Переключатель периода
            item {
                AnalyticsPeriodCard(
                    periodLabel = uiState.periodLabel,
                    canGoNext = uiState.canGoNextPeriod,
                    onPreviousClick = viewModel::onPreviousPeriod,
                    onNextClick = viewModel::onNextPeriod
                )
            }

            if (uiState.summary.items.isEmpty() && !uiState.isLoading) {
                item {
                    FinanceCard(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = FinanceTheme.spacing.large),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "За этот период расходов нет",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else if (uiState.summary.items.isNotEmpty()) {
                // 2. Кольцевая диаграмма
                item {
                    FinanceCard(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = FinanceTheme.spacing.small),
                            contentAlignment = Alignment.Center
                        ) {
                            SpendingDonutChart(
                                items = uiState.summary.items,
                                totalAmount = uiState.summary.totalAmount,
                                currencySymbol = uiState.currencySymbol,
                                selectedCategoryId = uiState.selectedCategoryId
                            )
                        }
                    }
                }

                // 3. Заголовок списка категорий
                item {
                    Text(
                        text = "Расходы по категориям",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = FinanceTheme.spacing.small)
                    )
                }

                // 4. Карточки категорий с прогресс-баром
                items(
                    items = uiState.summary.items,
                    key = { it.category.id }
                ) { spending ->
                    CategoryBreakdownCard(
                        spending = spending,
                        currencySymbol = uiState.currencySymbol,
                        isSelected = spending.category.id == uiState.selectedCategoryId,
                        onClick = { viewModel.onSelectCategory(spending.category.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AnalyticsPeriodCard(
    periodLabel: String,
    canGoNext: Boolean,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit
) {
    FinanceCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onPreviousClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = "Предыдущий период",
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Text(
                text = periodLabel,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            IconButton(
                onClick = onNextClick,
                enabled = canGoNext
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = "Следующий период",
                    tint = if (canGoNext) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f)
                    }
                )
            }
        }
    }
}

@Composable
private fun CategoryBreakdownCard(
    spending: CategorySpending,
    currencySymbol: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val categoryColor = Color(spending.category.colorHex)
    val progress = (spending.percentage / 100f).coerceIn(0f, 1f)

    FinanceCard(
        onClick = onClick,
        showBorder = !isSelected,
        modifier = if (isSelected) {
            Modifier.border(
                width = 2.dp,
                color = MaterialTheme.colorScheme.primary,
                shape = FinanceTheme.shapes.large
            )
        } else {
            Modifier
        }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(FinanceTheme.spacing.medium)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(categoryColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = CategoryIconMapper.getIcon(spending.category.iconName),
                    contentDescription = null,
                    tint = categoryColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = spending.category.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )

                    Spacer(modifier = Modifier.size(FinanceTheme.spacing.small))
                    MoneyText(
                        amount = spending.amount,
                        currencySymbol = currencySymbol,
                        style = MaterialTheme.typography.titleSmall
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(FinanceTheme.spacing.small)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progress)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .background(categoryColor)
                        )
                    }
                    Text(
                        text = "${spending.percentage.roundToInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}