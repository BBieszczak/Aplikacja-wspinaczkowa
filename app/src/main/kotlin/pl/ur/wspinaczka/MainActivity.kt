package pl.ur.wspinaczka

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import pl.ur.wspinaczka.data.ThemeMode
import pl.ur.wspinaczka.data.UserPreferencesStore
import pl.ur.wspinaczka.ui.ClimbingApp
import pl.ur.wspinaczka.ui.theme.WspinaczkaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val systemDark = isSystemInDarkTheme()
            var userPreferences by remember { mutableStateOf(UserPreferencesStore.load(this)) }

            val isDarkTheme = when (userPreferences.themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            WspinaczkaTheme(darkTheme = isDarkTheme, dynamicColor = false) {
                ClimbingApp(
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = {
                        val updated = userPreferences.copy(
                            themeMode = if (isDarkTheme) ThemeMode.LIGHT else ThemeMode.DARK,
                        )
                        userPreferences = updated
                        UserPreferencesStore.save(this, updated)
                    },
                    userPreferences = userPreferences,
                    onUpdatePreferences = { updated ->
                        userPreferences = updated
                        UserPreferencesStore.save(this, updated)
                    },
                    onResetPreferences = {
                        val reset = UserPreferencesStore.reset(this)
                        userPreferences = reset
                    },
                )
            }
        }
    }
}
