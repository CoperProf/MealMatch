package com.example.mealmatch.domain.model

/**
 * Thème choisi dans Settings : clair ou sombre.
 * Le thème clair s'applique tant que l'utilisateur n'a rien choisi.
 */
enum class ThemeMode {
    LIGHT,
    DARK;

    companion object {
        /** Thème utilisé avant tout choix de l'utilisateur. */
        val DEFAULT = LIGHT

        /**
         * Relit la valeur enregistrée. Une valeur absente, inconnue ou d'une ancienne version
         * (« SYSTEM ») donne le thème par défaut, sans planter.
         */
        fun fromStorage(value: String?): ThemeMode =
            entries.firstOrNull { it.name == value } ?: DEFAULT
    }
}
