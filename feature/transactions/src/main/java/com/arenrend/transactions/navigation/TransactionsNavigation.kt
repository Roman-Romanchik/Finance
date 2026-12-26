package com.arenrend.transactions.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.arenrend.transactions.TransactionsScreen
import kotlinx.serialization.Serializable

@Serializable
data object TransactionsRoute

fun NavGraphBuilder.transactionsScreen() {
    composable<TransactionsRoute> {
        TransactionsScreen()
    }
}
