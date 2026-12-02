package com.example.mealmatch.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.mealmatch.domain.model.ThemeMode

// Le rôle « tertiaire » de Material 3 sert d'accent (cœur des favoris).
private val LightColors = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnFilled,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightTextPrimary,
    secondary = LightSecondary,
    onSecondary = LightOnFilled,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightTextPrimary,
    tertiary = LightAccent,
    onTertiary = LightOnFilled,
    tertiaryContainer = LightAccentContainer,
    onTertiaryContainer = LightTextPrimary,
    error = LightError,
    onError = LightOnFilled,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightTextPrimary,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightBackground,
    onSurface = LightTextPrimary,
    surfaceVariant = LightCardSurface,
    onSurfaceVariant = LightTextSecondary,
    surfaceContainer = LightCardSurface,
    surfaceContainerLow = LightCardSurface,
    surfaceContainerHigh = LightCardSurface,
    surfaceContainerHighest = LightCardSurface,
    inverseSurface = DarkCardSurface,
    inverseOnSurface = DarkTextPrimary,
    inversePrimary = DarkPrimary,
    outline = LightOutline,
    outlineVariant = LightDivider
)

private val DarkColors = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnFilled,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkTextPrimary,
    secondary = DarkSecondary,
    onSecondary = DarkOnFilled,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkTextPrimary,
    tertiary = DarkAccent,
    onTertiary = DarkOnFilled,
    tertiaryContainer = DarkAccentContainer,
    onTertiaryContainer = DarkTextPrimary,
    error = DarkError,
    onError = DarkOnFilled,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkTextPrimary,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkBackground,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkCardSurface,
    onSurfaceVariant = DarkTextSecondary,
    surfaceContainer = DarkCardSurface,
    surfaceContainerLow = DarkCardSurface,
    surfaceContainerHigh = DarkCardSurface,
    surfaceContainerHighest = DarkCardSurface,
    inverseSurface = LightCardSurface,
    inverseOnSurface = LightTextPrimary,
    inversePrimary = LightPrimary,
    outline = DarkOutline,
    outlineVariant = DarkDivider
)

/** Le rôle « succès » n'existe pas dans Material 3 : il s'ajoute comme couleur personnalisée. */
@Immutable
data class SuccessColors(
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val onSuccessContainer: Color
)

private val LightSuccessColors = SuccessColors(
    success = LightSuccess,
    onSuccess = LightOnFilled,
    successContainer = LightSuccessContainer,
    onSuccessContainer = LightTextPrimary
)

private val DarkSuccessColors = SuccessColors(
    success = DarkSuccess,
    onSuccess = DarkOnFilled,
    successContainer = DarkSuccessContainer,
    onSuccessContainer = DarkTextPrimary
)

val LocalSuccessColors = staticCompositionLocalOf { LightSuccessColors }

/** Accès aux couleurs de succès : MealMatchTheme.success.success, etc. */
object MealMatchTheme {
    val success: SuccessColors
        @Composable get() = LocalSuccessColors.current
}

/** Thème résolu au sommet de l'interface (phase 4, 4.6) : clair ou sombre, choisi dans Settings (B-08). */
@Composable
fun MealMatchTheme(
    themeMode: ThemeMode,
    content: @Composable () -> Unit
) {
    val darkTheme = themeMode == ThemeMode.DARK
    CompositionLocalProvider(
        LocalSuccessColors provides if (darkTheme) DarkSuccessColors else LightSuccessColors
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = Typography,
            shapes = Shapes,
            content = content
        )
    }
}
