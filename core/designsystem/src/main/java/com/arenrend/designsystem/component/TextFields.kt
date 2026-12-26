package com.arenrend.designsystem.component

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldBuffer
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.insert
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.arenrend.designsystem.theme.FinanceTheme

@Composable
fun FinanceTextField(
    state: TextFieldState,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    singleLine: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onKeyboardAction: (() -> Unit)? = null,
) {
    OutlinedTextField(
        state = state,
        modifier = modifier.fillMaxWidth(),
        label = { Text(text = label) },
        placeholder = placeholder?.let { { Text(text = it) } },
        lineLimits = if (singleLine) {
            TextFieldLineLimits.SingleLine
        } else {
            TextFieldLineLimits.Default
        },
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        shape = FinanceTheme.shapes.medium,
        keyboardOptions = keyboardOptions,
        onKeyboardAction = onKeyboardAction?.let { action -> { action() } },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            focusedLabelColor = MaterialTheme.colorScheme.primary,
            cursorColor = MaterialTheme.colorScheme.primary
        )
    )
}

@Composable
fun AmountTextField(
    state: TextFieldState,
    currencySymbol: String,
    modifier: Modifier = Modifier,
    label: String = "Сумма",
    imeAction: ImeAction = ImeAction.Done,
    onDone: () -> Unit = {}
) {
    OutlinedTextField(
        state = state,
        modifier = modifier.fillMaxWidth(),
        label = { Text(text = label) },
        placeholder = { Text(text = "0") },
        lineLimits = TextFieldLineLimits.SingleLine,
        textStyle = MaterialTheme.typography.headlineMedium,
        shape = FinanceTheme.shapes.medium,
        suffix = {
            Text(
                text = currencySymbol,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
        },
        inputTransformation = IntegerAmountInputTransformation,
        outputTransformation = ThousandSeparatorOutputTransformation,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.NumberPassword,
            imeAction = imeAction
        ),
        onKeyboardAction = { onDone() },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
            focusedLabelColor = MaterialTheme.colorScheme.primary,
            cursorColor = MaterialTheme.colorScheme.primary
        )
    )
}

/** Удобное расширение для получения целой суммы Long из TextFieldState */
fun TextFieldState.toAmountLong(): Long = text.toString().toLongOrNull() ?: 0L

/** Разрешает только целые числа до 12 знаков без ведущих нулей */
private object IntegerAmountInputTransformation : InputTransformation {
    override fun TextFieldBuffer.transformInput() {
        val current = asCharSequence().toString()
        val filtered = current.filter { it.isDigit() }.trimStart('0').take(12)
        if (current != filtered) {
            replace(0, length, filtered)
        }
    }
}

/** Визуально расставляет пробелы между тысячами (125000 -> 125 000) с автоматическим маппингом курсора */
private object ThousandSeparatorOutputTransformation : OutputTransformation {
    override fun TextFieldBuffer.transformOutput() {
        if (length <= 3) return
        // Вставляем пробелы с конца каждые 3 символа — OutputTransformation сам пересчитает позицию курсора
        for (index in length - 3 downTo 1 step 3) {
            insert(index, " ")
        }
    }
}
