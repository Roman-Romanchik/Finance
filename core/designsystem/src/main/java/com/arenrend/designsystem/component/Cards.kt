package com.arenrend.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.arenrend.designsystem.theme.FinanceTheme

@Composable
fun FinanceCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    showBorder: Boolean = true,
    content: @Composable ColumnScope.() -> Unit
) {
    val border = if (showBorder) {
        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    } else null

    Surface(
        modifier = modifier.then(
            if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
        ),
        shape = FinanceTheme.shapes.large,
        color = containerColor,
        border = border
    ) {
        Column(
            modifier = Modifier.padding(FinanceTheme.spacing.medium),
            content = content
        )
    }
}

@Composable
fun AccountCard(
    accountName: String,
    balance: Long,
    currencySymbol: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    isAccent: Boolean = false,
    onClick: () -> Unit = {}
) {
    val gradient = if (isAccent) {
        Brush.linearGradient(
            colors = listOf(
                MaterialTheme.colorScheme.primary,
                MaterialTheme.colorScheme.secondary
            )
        )
    } else null

    val contentColor = if (isAccent) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Surface(
        modifier = modifier
            .clip(FinanceTheme.shapes.large)
            .clickable(onClick = onClick),
        shape = FinanceTheme.shapes.large,
        color = if (isAccent) Color.Transparent else MaterialTheme.colorScheme.surfaceContainer,
        border = if (!isAccent) {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        } else null
    ) {
        Box(
            modifier = Modifier
                .then(if (gradient != null) Modifier.background(gradient) else Modifier)
                .padding(FinanceTheme.spacing.medium)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(FinanceTheme.spacing.medium)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = accountName,
                        style = MaterialTheme.typography.titleSmall,
                        color = contentColor.copy(alpha = 0.85f)
                    )
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }

                MoneyText(
                    amount = balance,
                    currencySymbol = currencySymbol,
                    style = MaterialTheme.typography.headlineSmall,
                    colorOverride = contentColor
                )
            }
        }
    }
}
