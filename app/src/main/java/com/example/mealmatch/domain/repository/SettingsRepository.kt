package com.example.mealmatch.domain.repository

import com.example.mealmatch.domain.model.ThemeMode
import com.example.mealmatch.domain.model.UserSettings
import kotlinx.coroutines.flow.Flow

/** Préférences de l'utilisateur : uniquement le thème (D-014). */
interface SettingsRepository {

    val settings: Flow<UserSettings>

    /** L'écriture vit dans la portée de l'application, pas dans celle d'un écran (R-47). */
    fun setThemeMode(mode: ThemeMode)
}
