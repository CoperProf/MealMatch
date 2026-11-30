package com.example.mealmatch.domain.model

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK;

    companion object {
        /** RM-22 : valeur par défaut SYSTEM. Sur Android 7.0, SYSTEM reste clair (R-6). */
        val DEFAULT = SYSTEM

        /** Valeur absente ou inconnue : thème par défaut (phase 7, section 7.2). */
        fun fromStorage(value: String?): ThemeMode =
            entries.firstOrNull { it.name == value } ?: DEFAULT
    }
}
