package com.arenrend.settings.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import com.arenrend.designsystem.component.CategoryIconMapper
import com.arenrend.designsystem.component.FinanceTextField
import com.arenrend.designsystem.theme.FinanceTheme

private val CategoryColorPalette: List<Long> = listOf(
    0xFF980049, // Бордовый
    0xFFC62828, // Алый
    0xFFD84315, // Терракотовый
    0xFFEF6C00, // Янтарный
    0xFF2E7D32, // Изумрудный
    0xFF00838F, // Бирюзовый
    0xFF1565C0, // Сапфировый
    0xFF3949AB, // Индиго
    0xFF6A1B9A, // Сливовый
    0xFFAD1457, // Ягодный
    0xFF4E342E, // Кофейный
    0xFF546E7A  // Графитовый
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCategoryBottomSheet(
    onDismiss: () -> Unit,
    onConfirm: (name: String, iconName: String, colorHex: Long) -> Unit
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )
    val nameState = rememberTextFieldState()
    var selectedIconKey by remember { mutableStateOf(CategoryIconMapper.availableIcons.first().key) }
    var selectedColorHex by remember { mutableLongStateOf(CategoryColorPalette.first()) }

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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = FinanceTheme.spacing.medium)
                .padding(bottom = FinanceTheme.spacing.large),
            verticalArrangement = Arrangement.spacedBy(FinanceTheme.spacing.medium)
        ) {
            Text(
                text = "Новая категория",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            FinanceTextField(
                state = nameState,
                label = "Название категории",
                placeholder = "Например: Подписки"
            )

            // Выбор цвета
            Column(verticalArrangement = Arrangement.spacedBy(FinanceTheme.spacing.small)) {
                Text(
                    text = "Цвет",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(FinanceTheme.spacing.small),
                    verticalArrangement = Arrangement.spacedBy(FinanceTheme.spacing.small)
                ) {
                    CategoryColorPalette.forEach { colorHex ->
                        val isSelected = colorHex == selectedColorHex
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color(colorHex))
                                .then(
                                    if (isSelected) {
                                        Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                    } else {
                                        Modifier
                                    }
                                )
                                .clickable { selectedColorHex = colorHex },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Выбор иконки
            Column(verticalArrangement = Arrangement.spacedBy(FinanceTheme.spacing.small)) {
                Text(
                    text = "Иконка",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(FinanceTheme.spacing.small),
                    verticalArrangement = Arrangement.spacedBy(FinanceTheme.spacing.small)
                ) {
                    CategoryIconMapper.availableIcons.forEach { option ->
                        val isSelected = option.key == selectedIconKey
                        val accentColor = Color(selectedColorHex)

                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(FinanceTheme.shapes.medium)
                                .background(
                                    if (isSelected) {
                                        accentColor.copy(alpha = 0.2f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceContainer
                                    }
                                )
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) accentColor else MaterialTheme.colorScheme.outlineVariant,
                                    shape = FinanceTheme.shapes.medium
                                )
                                .clickable { selectedIconKey = option.key },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = option.icon,
                                contentDescription = option.label,
                                tint = if (isSelected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            val trimmedName = nameState.text.toString().trim()
            val isSaveEnabled = trimmedName.isNotEmpty()

            Button(
                onClick = {
                    if (isSaveEnabled) {
                        onConfirm(trimmedName, selectedIconKey, selectedColorHex)
                        onDismiss()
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
                    text = "Создать категорию",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Spacer(modifier = Modifier.height(FinanceTheme.spacing.small))
        }
    }
}
