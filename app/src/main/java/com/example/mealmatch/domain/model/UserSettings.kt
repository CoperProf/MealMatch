package com.example.mealmatch.domain.model

/** Préférences conservées d'une ouverture à l'autre de l'application (pour l'instant, seulement le thème). */
data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.DEFAULT
)
