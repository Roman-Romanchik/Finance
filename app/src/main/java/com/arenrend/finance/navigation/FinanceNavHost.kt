package com.arenrend.finance.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.arenrend.analytics.navigation.AnalyticsRoute
import com.arenrend.analytics.navigation.analyticsScreen
import com.arenrend.designsystem.component.FinanceBottomBar
import com.arenrend.designsystem.component.FinanceNavItem
import com.arenrend.designsystem.component.FinanceScaffold
import com.arenrend.home.navigation.HomeRoute
import com.arenrend.home.navigation.homeScreen
import com.arenrend.settings.navigation.SettingsRoute
import com.arenrend.settings.navigation.settingsScreen
import com.arenrend.transactions.navigation.TransactionsRoute
import com.arenrend.transactions.navigation.transactionsScreen

@Composable
fun FinanceAppContent(
    navController: NavHostController = rememberNavController()
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    fun navigateToTopLevel(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val navItems = listOf(
        FinanceNavItem(
            label = "Главная",
            selectedIcon = Icons.Rounded.Home,
            unselectedIcon = Icons.Outlined.Home,
            selected = currentDestination?.hierarchy?.any { it.hasRoute(HomeRoute::class) } == true,
            onClick = { navigateToTopLevel(HomeRoute) }
        ),
        FinanceNavItem(
            label = "Операции",
            selectedIcon = Icons.AutoMirrored.Rounded.ReceiptLong,
            unselectedIcon = Icons.AutoMirrored.Outlined.ReceiptLong,
            selected = currentDestination?.hierarchy?.any { it.hasRoute(TransactionsRoute::class) } == true,
            onClick = { navigateToTopLevel(TransactionsRoute) }
        ),
        FinanceNavItem(
            label = "Аналитика",
            selectedIcon = Icons.Rounded.PieChart,
            unselectedIcon = Icons.Outlined.PieChart,
            selected = currentDestination?.hierarchy?.any { it.hasRoute(AnalyticsRoute::class) } == true,
            onClick = { navigateToTopLevel(AnalyticsRoute) }
        ),
        FinanceNavItem(
            label = "Настройки",
            selectedIcon = Icons.Rounded.Settings,
            unselectedIcon = Icons.Outlined.Settings,
            selected = currentDestination?.hierarchy?.any { it.hasRoute(SettingsRoute::class) } == true,
            onClick = { navigateToTopLevel(SettingsRoute) }
        )
    )

    FinanceScaffold(
        bottomBar = {
            FinanceBottomBar(items = navItems)
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = HomeRoute,
            modifier = Modifier.padding(innerPadding)
        ) {
            homeScreen(
                onNavigateToTransactions = { navigateToTopLevel(TransactionsRoute) },
                onNavigateToAnalytics = { navigateToTopLevel(AnalyticsRoute) }
            )
            transactionsScreen()
            analyticsScreen()
            settingsScreen()
        }
    }
}
