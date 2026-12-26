package com.arenrend.designsystem.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import com.arenrend.designsystem.theme.FinanceTheme
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale
import kotlin.math.abs

enum class MoneySign {
    INCOME, EXPENSE, NEUTRAL
}

@Composable
fun MoneyText(
    amount: Long,
    currencySymbol: String,
    modifier: Modifier = Modifier,
    sign: MoneySign = MoneySign.NEUTRAL,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
    colorOverride: Color? = null
) {
    val color = colorOverride ?: when (sign) {
        MoneySign.INCOME -> FinanceTheme.colors.income
        MoneySign.EXPENSE -> FinanceTheme.colors.expense
        MoneySign.NEUTRAL -> MaterialTheme.colorScheme.onSurface
    }

    val prefix = when (sign) {
        MoneySign.INCOME -> "+"
        MoneySign.EXPENSE -> "−"
        MoneySign.NEUTRAL -> if (amount < 0) "−" else ""
    }

    val symbols = DecimalFormatSymbols(Locale.forLanguageTag("ru-RU")).apply {
        groupingSeparator = ' '
    }

    val formattedNumber = DecimalFormat("#,##0", symbols).format(abs(amount))

    Text(
        text = "$prefix$formattedNumber $currencySymbol",
        color = color,
        style = style,
        maxLines = 1,
        modifier = modifier
    )
}
