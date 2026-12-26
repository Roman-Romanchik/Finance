package com.arenrend.transactions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import com.arenrend.designsystem.component.MoneySign
import com.arenrend.designsystem.component.MoneyText
import com.arenrend.designsystem.theme.FinanceTheme
import com.arenrend.domain.model.Category
import com.arenrend.domain.model.ExpenseWithCategory
import com.arenrend.transactions.component.EditExpenseBottomSheet
import com.arenrend.transactions.util.TransactionsDateHelper

@Composable
fun TransactionsScreen(
    viewModel: TransactionsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    FinanceScaffold(
        topBar = {
            FinanceTopBar(title = "История операций")
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // 1. Переключатель периода + итоговая сумма по фильтру
            PeriodSelectorCard(
                periodLabel = uiState.periodLabel,
                totalAmount = uiState.totalFilteredAmount,
                currencySymbol = uiState.currencySymbol,
                canGoNext = uiState.canGoNextPeriod,
                onPreviousClick = viewModel::onPreviousPeriod,
                onNextClick = viewModel::onNextPeriod,
                modifier = Modifier.padding(horizontal = FinanceTheme.spacing.medium)
            )

            // 2. Горизонтальный фильтр по категориям
            CategoryFilterRow(
                categories = uiState.categories,
                selectedCategoryId = uiState.selectedCategoryId,
                onSelectCategory = viewModel::onSelectCategory
            )

            // 3. Список операций, сгруппированный по дням
            if (uiState.groupedExpenses.isEmpty() && !uiState.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(FinanceTheme.spacing.large),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "За выбранный период операций не найдено",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = FinanceTheme.spacing.medium,
                        end = FinanceTheme.spacing.medium,
                        top = FinanceTheme.spacing.small,
                        bottom = FinanceTheme.spacing.large
                    ),
                    verticalArrangement = Arrangement.spacedBy(FinanceTheme.spacing.small)
                ) {
                    uiState.groupedExpenses.forEach { dayGroup ->
                        item(key = "header_${dayGroup.date}") {
                            DayGroupHeader(
                                title = dayGroup.title,
                                dayTotal = dayGroup.dayTotal,
                                currencySymbol = uiState.currencySymbol,
                                modifier = Modifier.padding(
                                    top = FinanceTheme.spacing.small,
                                    bottom = FinanceTheme.spacing.extraSmall
                                )
                            )
                        }

                        items(
                            items = dayGroup.items,
                            key = { it.expense.id }
                        ) { item ->
                            TransactionItemCard(
                                item = item,
                                currencySymbol = uiState.currencySymbol,
                                onClick = { viewModel.onOpenEdit(item) }
                            )
                        }
                    }
                }
            }
        }
    }

    uiState.editingExpense?.let { expenseToEdit ->
        EditExpenseBottomSheet(
            item = expenseToEdit,
            categories = uiState.categories,
            currencySymbol = uiState.currencySymbol,
            onDismiss = viewModel::onDismissEdit,
            onSave = viewModel::onUpdateExpense,
            onDelete = viewModel::onDeleteExpense
        )
    }
}

@Composable
private fun PeriodSelectorCard(
    periodLabel: String,
    totalAmount: Long,
    currencySymbol: String,
    canGoNext: Boolean,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FinanceCard(modifier = modifier.fillMaxWidth()) {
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

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = periodLabel,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                MoneyText(
                    amount = totalAmount,
                    currencySymbol = currencySymbol,
                    style = MaterialTheme.typography.bodyMedium,
                    colorOverride = MaterialTheme.colorScheme.primary
                )
            }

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
private fun CategoryFilterRow(
    categories: List<Category>,
    selectedCategoryId: Long?,
    onSelectCategory: (Long?) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(
            horizontal = FinanceTheme.spacing.medium,
            vertical = FinanceTheme.spacing.small
        ),
        horizontalArrangement = Arrangement.spacedBy(FinanceTheme.spacing.small)
    ) {
        item(key = "filter_all") {
            FilterChip(
                selected = selectedCategoryId == null,
                onClick = { onSelectCategory(null) },
                label = { Text(text = "Все") },
                shape = FinanceTheme.shapes.small,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }

        items(categories, key = { it.id }) { category ->
            FilterChip(
                selected = selectedCategoryId == category.id,
                onClick = { onSelectCategory(category.id) },
                label = { Text(text = category.name) },
                leadingIcon = {
                    Icon(
                        imageVector = CategoryIconMapper.getIcon(category.iconName),
                        contentDescription = null,
                        tint = Color(category.colorHex),
                        modifier = Modifier.size(16.dp)
                    )
                },
                shape = FinanceTheme.shapes.small,
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    }
}
@Composable
private fun DayGroupHeader(
    title: String,
    dayTotal: Long,
    currencySymbol: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        MoneyText(
            amount = dayTotal,
            currencySymbol = currencySymbol,
            style = MaterialTheme.typography.labelLarge,
            colorOverride = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
@Composable
private fun TransactionItemCard(
    item: ExpenseWithCategory,
    currencySymbol: String,
    onClick: () -> Unit
) {
    val categoryColor = Color(item.category.colorHex)
    val formattedTime = remember(item.expense.timestamp) {
        TransactionsDateHelper.formatTime(item.expense.timestamp)
    }
    FinanceCard(onClick = onClick) {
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
                    imageVector = CategoryIconMapper.getIcon(item.category.iconName),
                    contentDescription = null,
                    tint = categoryColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = item.category.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val subtitle = if (item.expense.note.isNotBlank()) {
                    "${item.expense.note} • $formattedTime"
                } else {
                    formattedTime
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            MoneyText(
                amount = item.expense.amount,
                currencySymbol = currencySymbol,
                sign = MoneySign.EXPENSE,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}