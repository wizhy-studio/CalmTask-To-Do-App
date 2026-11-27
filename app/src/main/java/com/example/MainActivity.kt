package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.ThemeViewModel
import com.example.ui.navigation.CalmTaskApp
import com.example.ui.theme.CalmTaskTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContainer = (application as CalmTaskApplication).container

        setContent {
            val themeViewModel: ThemeViewModel = viewModel(
                factory = ThemeViewModel.factory(appContainer.settingsRepository)
            )
            val themeMode by themeViewModel.themeMode.collectAsStateWithLifecycle()

            CalmTaskTheme(themeMode = themeMode) {
                CalmTaskApp(
                    themeMode = themeMode,
                    onSelectThemeMode = themeViewModel::setThemeMode,
                    taskRepository = appContainer.taskRepository,
                    taskListRepository = appContainer.taskListRepository,
                    settingsRepository = appContainer.settingsRepository
                )
            }
        }
    }
}
