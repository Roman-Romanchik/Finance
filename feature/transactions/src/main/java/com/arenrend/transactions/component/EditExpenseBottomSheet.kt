package com.arenrend.transactions.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.arenrend.designsystem.component.AmountTextField
import com.arenrend.designsystem.component.CategoryIconMapper
import com.arenrend.designsystem.component.FinanceTextField
import com.arenrend.designsystem.component.toAmountLong
import com.arenrend.designsystem.theme.FinanceTheme
import com.arenrend.domain.model.Category
import com.arenrend.domain.model.Expense
import com.arenrend.domain.model.ExpenseWithCategory

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditExpenseBottomSheet(
    item: ExpenseWithCategory,
    categories: List<Category>,
    currencySymbol: String,
    onDismiss: () -> Unit,
    onSave: (Expense) -> Unit,
    onDelete: (Long) -> Unit
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )
    val amountState = rememberTextFieldState(initialText = item.expense.amount.toString())
    val noteState = rememberTextFieldState(initialText = item.expense.note)
    var selectedCategoryId by remember(item.expense.id) {
        mutableLongStateOf(item.expense.categoryId)
    }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = FinanceTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(horizontal = FinanceTheme.spacing.medium)
                .padding(bottom = FinanceTheme.spacing.large),
            verticalArrangement = Arrangement.spacedBy(FinanceTheme.spacing.medium)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Редактировать расход",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )

                IconButton(onClick = { showDeleteConfirm = true }) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Удалить расход",
                        tint = FinanceTheme.colors.expense
                    )
                }
            }

            AmountTextField(
                state = amountState,
                currencySymbol = currencySymbol,
                imeAction = ImeAction.Next
            )

            Column(verticalArrangement = Arrangement.spacedBy(FinanceTheme.spacing.small)) {
                Text(
                    text = "Категория",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(FinanceTheme.spacing.small),
                    contentPadding = PaddingValues(vertical = FinanceTheme.spacing.extraSmall)
                ) {
                    items(categories, key = { it.id }) { category ->
                        EditCategoryChip(
                            category = category,
                            isSelected = category.id == selectedCategoryId,
                            onClick = { selectedCategoryId = category.id }
                        )
                    }
                }
            }

            FinanceTextField(
                state = noteState,
                label = "Комментарий",
                placeholder = "Например: Обед"
            )

            val currentAmount = amountState.toAmountLong()
            val isSaveEnabled = currentAmount > 0L && selectedCategoryId > 0L

            Button(
                onClick = {
                    if (isSaveEnabled) {
                        onSave(
                            item.expense.copy(
                                amount = currentAmount,
                                categoryId = selectedCategoryId,
                                note = noteState.text.toString().trim()
                            )
                        )
                    }
                },
                enabled = isSaveEnabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = FinanceTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(
                    text = "Сохранить изменения",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Spacer(modifier = Modifier.height(FinanceTheme.spacing.small))
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(text = "Удалить операцию?") },
            text = { Text(text = "Эта трата будет удалена без возможности восстановления.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete(item.expense.id)
                    }
                ) {
                    Text(
                        text = "Удалить",
                        color = FinanceTheme.colors.expense
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(text = "Отмена")
                }
            }
        )
    }
}

@Composable
private fun EditCategoryChip(
    category: Category,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val categoryColor = Color(category.colorHex)
    val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    val containerColor = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
    } else {
        MaterialTheme.colorScheme.surfaceContainer
    }

    Row(
        modifier = Modifier
            .clip(FinanceTheme.shapes.medium)
            .background(containerColor)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = borderColor,
                shape = FinanceTheme.shapes.medium
            )
            .clickable(onClick = onClick)
            .padding(
                horizontal = FinanceTheme.spacing.medium,
                vertical = FinanceTheme.spacing.small
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(FinanceTheme.spacing.small)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(categoryColor.copy(alpha = 0.18f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = CategoryIconMapper.getIcon(category.iconName),
                contentDescription = null,
                tint = categoryColor,
                modifier = Modifier.size(16.dp)
            )
        }

        Text(
            text = category.name,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}