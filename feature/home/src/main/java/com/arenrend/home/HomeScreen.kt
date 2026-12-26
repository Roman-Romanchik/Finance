package com.arenrend.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import com.arenrend.designsystem.component.CategoryIconMapper
import com.arenrend.designsystem.component.FinanceCard
import com.arenrend.designsystem.component.FinancePullToRefresh
import com.arenrend.designsystem.component.FinanceScaffold
import com.arenrend.designsystem.component.FinanceTopBar
import com.arenrend.designsystem.component.MoneySign
import com.arenrend.designsystem.component.MoneyText
import com.arenrend.designsystem.theme.FinanceTheme
import com.arenrend.domain.model.CategorySpending
import com.arenrend.domain.model.ExpenseWithCategory
import com.arenrend.home.component.AddExpenseBottomSheet
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomeScreen(
    onNavigateToTransactions: () -> Unit,
    onNavigateToAnalytics: () -> Unit,
    viewModel: HomeViewModel = androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel(checkNotNull(
        LocalViewModelStoreOwner.current) {
                "No ViewModelStoreOwner was provided via LocalViewModelStoreOwner"
            }, null)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showAddSheet by remember { mutableStateOf(false) }

    FinanceScaffold(
        topBar = {
            FinanceTopBar(title = "Мои расходы")
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddSheet = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = FinanceTheme.shapes.large
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Добавить расход"
                )
            }
        }
    ) { innerPadding ->
        FinancePullToRefresh(
            isRefreshing = uiState.isRefreshing,
            onRefresh = viewModel::onRefresh,
            modifier = Modifier.padding(innerPadding)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = FinanceTheme.spacing.medium,
                    end = FinanceTheme.spacing.medium,
                    top = FinanceTheme.spacing.small,
                    bottom = 88.dp // отступ под FAB
                ),
                verticalArrangement = Arrangement.spacedBy(FinanceTheme.spacing.large)
            ) {
                // 1. Акцентная карточка итогов за текущий период
                item {
                    PeriodTotalCard(
                        periodLabel = uiState.periodLabel,
                        totalSpent = uiState.totalSpent,
                        currencySymbol = uiState.currencySymbol
                    )
                }

                // 2. Топ категорий за период
                if (uiState.topCategories.isNotEmpty()) {
                    item {
                        TopCategoriesSection(
                            items = uiState.topCategories,
                            currencySymbol = uiState.currencySymbol,
                            onSeeAllClick = onNavigateToAnalytics
                        )
                    }
                }

                // 3. Последние траты
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Последние траты",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        if (uiState.recentExpenses.isNotEmpty()) {
                            TextButton(onClick = onNavigateToTransactions) {
                                Text(text = "Все операции")
                            }
                        }
                    }
                }

                if (uiState.recentExpenses.isEmpty() && !uiState.isLoading) {
                    item {
                        EmptyExpensesPlaceholder()
                    }
                } else {
                    items(
                        items = uiState.recentExpenses,
                        key = { it.expense.id }
                    ) { item ->
                        RecentExpenseRow(
                            item = item,
                            currencySymbol = uiState.currencySymbol
                        )
                    }
                }
            }
        }
    }

    if (showAddSheet && uiState.allCategories.isNotEmpty()) {
        AddExpenseBottomSheet(
            categories = uiState.allCategories,
            defaultCategoryId = uiState.defaultCategoryId,
            currencySymbol = uiState.currencySymbol,
            onDismiss = { showAddSheet = false },
            onConfirm = viewModel::onAddExpense
        )
    }
}

@Composable
private fun PeriodTotalCard(
    periodLabel: String,
    totalSpent: Long,
    currencySymbol: String
) {
    val gradient = Brush.linearGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.secondary
        )
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = FinanceTheme.shapes.large,
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .background(gradient)
                .padding(FinanceTheme.spacing.large)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(FinanceTheme.spacing.small)
            ) {
                Text(
                    text = "Потрачено за период ($periodLabel)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                )

                MoneyText(
                    amount = totalSpent,
                    currencySymbol = currencySymbol,
                    style = MaterialTheme.typography.displaySmall,
                    colorOverride = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}

@Composable
private fun TopCategoriesSection(
    items: List<CategorySpending>,
    currencySymbol: String,
    onSeeAllClick: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(FinanceTheme.spacing.small)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Топ категорий",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            TextButton(onClick = onSeeAllClick) {
                Text(text = "Аналитика")
            }
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(FinanceTheme.spacing.small)
        ) {
            items(items, key = { it.category.id }) { spending ->
                val categoryColor = Color(spending.category.colorHex)
                FinanceCard(
                    modifier = Modifier.width(156.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(categoryColor.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = CategoryIconMapper.getIcon(spending.category.iconName),
                                contentDescription = null,
                                tint = categoryColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = "${spending.percentage.toInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(FinanceTheme.spacing.medium))
                    Text(
                        text = spending.category.name,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(FinanceTheme.spacing.extraSmall))
                    MoneyText(
                        amount = spending.amount,
                        currencySymbol = currencySymbol,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}
@Composable
private fun RecentExpenseRow(
    item: ExpenseWithCategory,
    currencySymbol: String
) {
    val categoryColor = Color(item.category.colorHex)
    val formattedTime = remember(item.expense.timestamp) {
        val formatter = DateTimeFormatter.ofPattern("d MMM, HH:mm", Locale.forLanguageTag("ru-RU"))
        Instant.ofEpochMilli(item.expense.timestamp)
            .atZone(ZoneId.systemDefault())
            .format(formatter)
    }
    FinanceCard {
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
@Composable
private fun EmptyExpensesPlaceholder() {
    FinanceCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = FinanceTheme.spacing.medium),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(FinanceTheme.spacing.small)
        ) {
            Text(
                text = "За этот период трат пока нет",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "Нажмите «+» внизу экрана, чтобы записать первую покупку",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}