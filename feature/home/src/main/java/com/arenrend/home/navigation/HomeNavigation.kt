package com.arenrend.home.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.arenrend.home.HomeScreen
import kotlinx.serialization.Serializable

@Serializable
data object HomeRoute

fun NavGraphBuilder.homeScreen(
    onNavigateToTransactions: () -> Unit,
    onNavigateToAnalytics: () -> Unit
) {
    composable<HomeRoute> {
        HomeScreen(
            onNavigateToTransactions = onNavigateToTransactions,
            onNavigateToAnalytics = onNavigateToAnalytics
        )
    }
}
