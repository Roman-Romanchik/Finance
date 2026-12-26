package com.arenrend.analytics.component

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.arenrend.designsystem.component.MoneyText
import com.arenrend.domain.model.CategorySpending

@Composable
fun SpendingDonutChart(
    items: List<CategorySpending>,
    totalAmount: Long,
    currencySymbol: String,
    selectedCategoryId: Long?,
    modifier: Modifier = Modifier
) {
    val selectedItem = items.firstOrNull { it.category.id == selectedCategoryId }
    val centerTitle = selectedItem?.category?.name ?: "Всего трат"
    val centerAmount = selectedItem?.amount ?: totalAmount

    Box(
        modifier = modifier.size(220.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(220.dp)) {
            val baseStrokeWidth = 28.dp.toPx()
            val selectedStrokeWidth = 36.dp.toPx()
            val diameter = size.minDimension - selectedStrokeWidth
            val topLeft = Offset(selectedStrokeWidth / 2f, selectedStrokeWidth / 2f)
            val arcSize = Size(diameter, diameter)

            val gapDegrees = if (items.size > 1) 3f else 0f
            val totalGap = gapDegrees * items.size
            val availableSweep = (360f - totalGap).coerceAtLeast(0f)

            var startAngle = -90f

            items.forEach { item ->
                val isSelected = item.category.id == selectedCategoryId
                val sweepAngle = (item.percentage / 100f) * availableSweep
                val strokeWidth = if (isSelected) selectedStrokeWidth else baseStrokeWidth
                val alpha = if (selectedCategoryId == null || isSelected) 1f else 0.35f

                if (sweepAngle > 0f) {
                    drawArc(
                        color = Color(item.category.colorHex).copy(alpha = alpha),
                        startAngle = startAngle,
                        sweepAngle = sweepAngle,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                    )
                }

                startAngle += sweepAngle + gapDegrees
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = centerTitle,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            MoneyText(
                amount = centerAmount,
                currencySymbol = currencySymbol,
                style = MaterialTheme.typography.headlineSmall,
                colorOverride = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
