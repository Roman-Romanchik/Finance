package com.arenrend.finance

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.arenrend.designsystem.theme.FinanceAppTheme
import com.arenrend.finance.navigation.FinanceAppContent
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val mainViewModel: MainViewModel = hiltViewModel()
            val darkThemeSetting by mainViewModel.darkThemeState.collectAsStateWithLifecycle()
            val isDarkTheme = darkThemeSetting ?: isSystemInDarkTheme()

            FinanceAppTheme(darkTheme = isDarkTheme) {
                FinanceAppContent()
            }
        }
    }
}
