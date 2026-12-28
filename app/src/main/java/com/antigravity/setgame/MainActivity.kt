package com.antigravity.setgame

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import com.antigravity.setgame.data.PreferencesStore
import com.antigravity.setgame.model.ThemePreference
import com.antigravity.setgame.ui.SetGameScreen
import com.antigravity.setgame.ui.SetGameViewModel
import com.antigravity.setgame.ui.theme.SetTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val store = remember { PreferencesStore(applicationContext) }
            val viewModel: SetGameViewModel = viewModel(
                factory = SetGameViewModel.factory(store)
            )
            val settings by viewModel.settings.collectAsState()
            val systemDark = isSystemInDarkTheme()
            val useDarkTheme = when (settings.themePreference) {
                ThemePreference.SYSTEM -> systemDark
                ThemePreference.LIGHT -> false
                ThemePreference.DARK -> true
            }

            DisposableEffect(useDarkTheme) {
                val barStyle = if (useDarkTheme) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(
                    statusBarStyle = barStyle,
                    navigationBarStyle = barStyle
                )
                onDispose {}
            }

            SetTheme(
                darkTheme = useDarkTheme,
                colorblindPalette = settings.colorblindPalette
            ) {
                SetGameScreen(viewModel = viewModel)
            }
        }
    }
}
