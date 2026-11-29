package com.space.fandroid

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.space.fandroid.data.preferences.ReaderSettings
import com.space.fandroid.ui.VnoiApp
import com.space.fandroid.ui.theme.VnoiStudyTheme
import com.space.fandroid.ui.theme.isLightAppearance

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.isNavigationBarContrastEnforced = false

        val container = (application as VnoiApplication).container

        setContent {
            val readerSettings by container.wikiRepository.readerSettings
                .collectAsStateWithLifecycle(initialValue = ReaderSettings())
            val isSystemDark = isSystemInDarkTheme()
            val lightBars = isLightAppearance(readerSettings.theme, isSystemDark)

            val view = LocalView.current
            if (!view.isInEditMode) {
                SideEffect {
                    val controller = WindowCompat.getInsetsController(window, view)
                    controller.isAppearanceLightStatusBars = lightBars
                    controller.isAppearanceLightNavigationBars = lightBars
                }
            }

            VnoiStudyTheme(
                readerTheme = readerSettings.theme,
                useDynamicColor = readerSettings.useDynamicColor,
            ) {
                VnoiApp(container = container)
            }
        }
    }
}
