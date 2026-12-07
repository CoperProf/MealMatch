package com.example.mealmatch

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mealmatch.domain.model.ThemeMode
import com.example.mealmatch.domain.model.UserSettings
import com.example.mealmatch.ui.navigation.MealMatchNavigation
import com.example.mealmatch.ui.theme.MealMatchTheme

/** Seule activité : applique le thème et accueille la navigation. Aucune logique métier ici. */
class MainActivity : ComponentActivity() {

    /** Affiche l'interface Compose dans le thème choisi par l'utilisateur. */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as MealMatchApp).container

        setContent {
            // Rien n'est dessiné tant que le thème n'a pas été lu : évite un flash du mauvais thème au démarrage.
            val settings: UserSettings? by container.settingsRepository.settings
                .collectAsStateWithLifecycle(initialValue = null)

            settings?.let { loaded ->
                LaunchedEffect(loaded.themeMode) { applySystemBars(loaded.themeMode) }
                MealMatchTheme(themeMode = loaded.themeMode) {
                    MealMatchNavigation()
                }
            }
        }
    }

    /** Les icônes des barres système suivent le thème de l'application, pas celui du téléphone. */
    private fun applySystemBars(themeMode: ThemeMode) {
        val isDark = themeMode == ThemeMode.DARK
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { isDark },
            navigationBarStyle = SystemBarStyle.auto(LIGHT_SCRIM, DARK_SCRIM) { isDark }
        )
    }

    private companion object {
        // Voiles par défaut d'enableEdgeToEdge, utiles avec la navigation à trois boutons.
        val LIGHT_SCRIM = Color.argb(0xe6, 0xFF, 0xFF, 0xFF)
        val DARK_SCRIM = Color.argb(0x80, 0x1b, 0x1b, 0x1b)
    }
}
