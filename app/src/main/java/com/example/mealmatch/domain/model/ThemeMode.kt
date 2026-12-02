package com.example.mealmatch.domain.model

/**
 * Thème choisi dans Settings. Décision de l'équipe (B-08) : seulement clair et sombre,
 * sans mode « System » ; le thème clair est imposé par défaut.
 */
enum class ThemeMode {
    LIGHT,
    DARK;

    companion object {
        val DEFAULT = LIGHT

        /** Valeur absente, inconnue ou ancienne (« SYSTEM ») : thème par défaut (phase 7, 7.2). */
        fun fromStorage(value: String?): ThemeMode =
            entries.firstOrNull { it.name == value } ?: DEFAULT
    }
}
