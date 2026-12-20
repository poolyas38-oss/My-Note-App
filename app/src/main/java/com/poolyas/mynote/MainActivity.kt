package com.poolyas.mynote

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.poolyas.mynote.data.ThemeMode
import com.poolyas.mynote.ui.AppNavigation
import com.poolyas.mynote.ui.theme.MyNoteTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val settings = (application as NotepadApp).settings
        setContent {
            val mode by settings.themeMode.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val dark = when (mode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            MyNoteTheme(darkTheme = dark) {
                AppNavigation(
                    isDark = dark,
                    onToggleTheme = {
                        settings.setThemeMode(if (dark) ThemeMode.LIGHT else ThemeMode.DARK)
                    }
                )
            }
        }
    }
}
