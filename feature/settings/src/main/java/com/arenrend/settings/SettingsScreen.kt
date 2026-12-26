package com.arenrend.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.arenrend.designsystem.component.CategoryIconMapper
import com.arenrend.designsystem.component.FinanceCard
import com.arenrend.designsystem.component.FinanceScaffold
import com.arenrend.designsystem.component.FinanceTopBar
import com.arenrend.designsystem.theme.FinanceTheme
import com.arenrend.domain.model.Category
import com.arenrend.settings.component.AddCategoryBottomSheet

private val SupportedCurrencies = listOf("₽", "$", "€", "₸", "Br", "£")

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showAddCategorySheet by remember { mutableStateOf(false) }
    var showDayPickerDialog by remember { mutableStateOf(false) }

    FinanceScaffold(
        topBar = {
            FinanceTopBar(title = "Настройки")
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
            // Секция 1: Общие настройки
            item {
                Text(
                    text = "Общие",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // Валюта
            item {
                FinanceCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(FinanceTheme.spacing.small)) {
                        Text(
                            text = "Валюта отображения",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(FinanceTheme.spacing.small)) {
                            SupportedCurrencies.forEach { symbol ->
                                FilterChip(
                                    selected = uiState.currencySymbol == symbol,
                                    onClick = { viewModel.onCurrencyChange(symbol) },
                                    label = { Text(text = symbol) },
                                    shape = FinanceTheme.shapes.small,
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Начало финансового месяца
            item {
                FinanceCard(
                    onClick = { showDayPickerDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Начало финансового месяца",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Период для расчёта трат на главном экране и в аналитике",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Text(
                            text = "${uiState.firstDayOfMonth}-е число",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(start = FinanceTheme.spacing.medium)
                        )
                    }
                }
            }

            // Категория по умолчанию
            item {
                FinanceCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(FinanceTheme.spacing.small)) {
                        Text(
                            text = "Категория по умолчанию",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Выбирается автоматически при добавлении новой траты",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(FinanceTheme.spacing.small)
                        ) {
                            item(key = "default_none") {
                                FilterChip(
                                    selected = uiState.defaultCategoryId == null,
                                    onClick = { viewModel.onDefaultCategoryChange(null) },
                                    label = { Text(text = "Не выбрана") },
                                    shape = FinanceTheme.shapes.small,
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                )
                            }

                            items(uiState.categories, key = { "default_${it.id}" }) { category ->
                                FilterChip(
                                    selected = uiState.defaultCategoryId == category.id,
                                    onClick = { viewModel.onDefaultCategoryChange(category.id) },
                                    label = { Text(text = category.name) },
                                    shape = FinanceTheme.shapes.small,
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Тема оформления
            item {
                FinanceCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(FinanceTheme.spacing.small)) {
                        Text(
                            text = "Тема оформления",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        val options = listOf(
                            null to "Системная",
                            false to "Светлая",
                            true to "Тёмная"
                        )
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            options.forEachIndexed { index, [themeValue, label] ->
                                SegmentedButton(
                                    selected = uiState.darkTheme == themeValue,
                                    onClick = { viewModel.onDarkThemeChange(themeValue) },
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = index,
                                        count = options.size
                                    )
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }
                        }
                    }
                }
            }
// Секция 2: Категории расходов
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = FinanceTheme.spacing.small),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Категории расходов",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    TextButton(onClick = { showAddCategorySheet = true }) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Добавить",
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }
                }
            }
            items(
                items = uiState.categories,
                key = { it.id }
            ) { category ->
                CategoryManageRow(
                    category = category,
                    canDelete = uiState.categories.size > 1,
                    onDeleteClick = { viewModel.onRequestDeleteCategory(category) }
                )
            }
        }
    }
    if (showAddCategorySheet) {
        AddCategoryBottomSheet(
            onDismiss = { showAddCategorySheet = false },
            onConfirm = viewModel::onCreateCategory
        )
    }
    if (showDayPickerDialog) {
        FirstDayPickerDialog(
            selectedDay = uiState.firstDayOfMonth,
            onDismiss = { showDayPickerDialog = false },
            onSelectDay = { day ->
                viewModel.onFirstDayOfMonthChange(day)
                showDayPickerDialog = false
            }
        )
    }
    uiState.deletePrompt?.let { prompt ->
        DeleteCategoryWarningDialog(
            prompt = prompt,
            onDismiss = viewModel::onDismissDeleteDialog,
            onConfirm = viewModel::onConfirmDeleteCategory
        )
    }
}
@Composable
private fun CategoryManageRow(
    category: Category,
    canDelete: Boolean,
    onDeleteClick: () -> Unit
) {
    val categoryColor = Color(category.colorHex)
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
                    imageVector = CategoryIconMapper.getIcon(category.iconName),
                    contentDescription = null,
                    tint = categoryColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = category.name,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (canDelete) {
                IconButton(onClick = onDeleteClick) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Удалить категорию",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
@Composable
private fun DeleteCategoryWarningDialog(
    prompt: CategoryDeletePrompt,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val message = if (prompt.expenseCount > 0) {
        "На категорию «${prompt.category.name}» записано трат: ${prompt.expenseCount}. " +
                "При удалении категории все связанные с ней траты также будут удалены навсегда. Продолжить?"
    } else {
        "Удалить категорию «${prompt.category.name}»?"
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (prompt.expenseCount > 0) "Внимание! Есть привязанные траты" else "Удаление категории"
            )
        },
        text = { Text(text = message) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    text = "Удалить",
                    color = FinanceTheme.colors.expense
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Отмена")
            }
        }
    )
}
@Composable
private fun FirstDayPickerDialog(
    selectedDay: Int,
    onDismiss: () -> Unit,
    onSelectDay: (Int) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Выберите день месяца") },
        text = {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                (1..28).forEach { day ->
                    val isSelected = day == selectedDay
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(
                                if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainer
                                }
                            )
                            .clickable { onSelectDay(day) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = day.toString(),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Закрыть")
            }
        }
    )
}