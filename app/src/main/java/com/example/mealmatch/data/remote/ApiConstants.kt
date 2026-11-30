package com.example.mealmatch.data.remote

import java.util.Locale

/** Un seul endroit pour l'adresse de base, la clé et les réglages réseau (phase 6, 8.1). */
object ApiConstants {

    /** Clé de test gratuite « 1 », pour le développement et l'éducation. */
    private const val API_KEY = "1"

    const val BASE_URL = "https://www.themealdb.com/api/json/v1/$API_KEY/"

    /** Forme de l'adresse écrite dans le journal, sans la clé (phase 6, 7.4). */
    const val LOGGED_BASE_URL = "https://www.themealdb.com/api/json/v1/{key}/"

    const val ENDPOINT_FILTER = "filter.php"
    const val ENDPOINT_LOOKUP = "lookup.php"
    const val PARAM_INGREDIENT = "i"
    const val PARAM_MEAL_ID = "i"

    const val CONNECT_TIMEOUT_SECONDS = 10L
    const val READ_TIMEOUT_SECONDS = 15L

    /** Requêtes simultanées au plus (phase 6, 2.6). */
    const val MAX_PARALLEL_REQUESTS = 4

    /** Attente avant l'unique nouvelle tentative (phase 6, 7.2). */
    const val RETRY_DELAY_MILLIS = 500L

    /** Paramètre d'ingrédient : minuscules, espaces remplacés par des tirets bas (phase 6, 2.4). */
    fun ingredientParameter(name: String): String =
        name.trim()
            .lowercase(Locale.ROOT)
            .replace(Regex("\\s+"), "_")
}
