package com.example.mealmatch.domain.model

/** Préférences conservées entre deux sessions : uniquement le thème (D-014). */
data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.DEFAULT
)
