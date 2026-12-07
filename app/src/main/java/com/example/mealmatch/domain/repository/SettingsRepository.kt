package com.example.mealmatch.domain.repository

import com.example.mealmatch.domain.model.ThemeMode
import com.example.mealmatch.domain.model.UserSettings
import kotlinx.coroutines.flow.Flow

/** Préférences de l'utilisateur, conservées entre deux ouvertures de l'application. */
interface SettingsRepository {

    /** Préférences actuelles ; émet une nouvelle valeur à chaque changement. */
    val settings: Flow<UserSettings>

    /**
     * Enregistre le thème. Fonction non suspendue : l'écriture se fait en arrière-plan, dans une portée
     * liée à l'application, pour ne pas être annulée si l'utilisateur quitte Settings aussitôt.
     */
    fun setThemeMode(mode: ThemeMode)
}
