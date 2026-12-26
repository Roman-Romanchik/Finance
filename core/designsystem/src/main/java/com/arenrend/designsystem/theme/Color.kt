package com.arenrend.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Светлая тема (Строгий светлый фон + глубокий бордовый и яркий ягодный акценты)
val PrimaryLight = Color(0xFF980049)           // Насыщенный бордовый
val OnPrimaryLight = Color(0xFFFFFFFF)
val PrimaryContainerLight = Color(0xFFFFD9E2)  // Нежный розово-румяный контейнер
val OnPrimaryContainerLight = Color(0xFF3E001D)

val SecondaryLight = Color(0xFF8E244D)         // Ярко-малиновый / ягодный акцент
val OnSecondaryLight = Color(0xFFFFFFFF)
val SecondaryContainerLight = Color(0xFFFFD9E3)
val OnSecondaryContainerLight = Color(0xFF3A071E)

val TertiaryLight = Color(0xFF7B3E5E)          // Сливово-розовый для графиков и доп. акцентов
val OnTertiaryLight = Color(0xFFFFFFFF)
val TertiaryContainerLight = Color(0xFFFFD8E8)
val OnTertiaryContainerLight = Color(0xFF300820)

val BackgroundLight = Color(0xFFFCF8F9)        // Строгий светлый фон с легким теплым подтоном
val SurfaceLight = Color(0xFFFCF8F9)
val SurfaceContainerLight = Color(0xFFF6ECEE)  // Фон карточек
val SurfaceContainerHighLight = Color(0xFFEEE2E5)
val OutlineLight = Color(0xFF847377)
val OutlineVariantLight = Color(0xFFD6C2C6)

// Темная тема (Глубокий графитово-винный фон + яркие кораллово-розовые акценты)
val PrimaryDark = Color(0xFFFFB0C8)            // Яркий розовый акцент
val OnPrimaryDark = Color(0xFF5E002B)
val PrimaryContainerDark = Color(0xFF7D003B)     // Глубокий винный контейнер
val OnPrimaryContainerDark = Color(0xFFFFD9E2)

val SecondaryDark = Color(0xFFFFB1C9)
val OnSecondaryDark = Color(0xFF56112E)
val SecondaryContainerDark = Color(0xFF722944)
val OnSecondaryContainerDark = Color(0xFFFFD9E3)

val TertiaryDark = Color(0xFFECB8D0)
val OnTertiaryDark = Color(0xFF481C35)
val TertiaryContainerDark = Color(0xFF61324B)
val OnTertiaryContainerDark = Color(0xFFFFD8E8)

val BackgroundDark = Color(0xFF171113)         // Глубокий темный с винным оттенком
val SurfaceDark = Color(0xFF171113)
val SurfaceContainerDark = Color(0xFF241B1E)   // Фон карточек
val SurfaceContainerHighDark = Color(0xFF2F2528)
val OutlineDark = Color(0xFF9F8C91)
val OutlineVariantDark = Color(0xFF524347)

// Семантические цвета для операций
@Immutable
data class FinanceColors(
    val income: Color,
    val incomeContainer: Color,
    val expense: Color,
    val expenseContainer: Color,
    val transfer: Color,
    val transferContainer: Color,
)

val LightFinanceColors = FinanceColors(
    income = Color(0xFF0E6E37),
    incomeContainer = Color(0xFFD5F7DF),
    expense = Color(0xFFC61649),
    expenseContainer = Color(0xFFFFD9DF),
    transfer = Color(0xFF3E5AA9),
    transferContainer = Color(0xFFDCE1FF),
)

val DarkFinanceColors = FinanceColors(
    income = Color(0xFF7BDC9A),
    incomeContainer = Color(0xFF005226),
    expense = Color(0xFFFF859E),
    expenseContainer = Color(0xFF8F0031),
    transfer = Color(0xFFB4C5FF),
    transferContainer = Color(0xFF23418F),
)

val LocalFinanceColors = staticCompositionLocalOf { LightFinanceColors }
