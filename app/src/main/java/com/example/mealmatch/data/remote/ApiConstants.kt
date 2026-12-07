package com.example.mealmatch.data.remote

import java.util.Locale

/** Constantes de l'API TheMealDB : adresse, clé, chemins, paramètres et réglages réseau, réunis au même endroit. */
object ApiConstants {

    /** Clé de test gratuite « 1 », pour le développement et l'éducation. */
    private const val API_KEY = "1"

    const val BASE_URL = "https://www.themealdb.com/api/json/v1/$API_KEY/"

    /** Adresse affichée dans le journal de débogage, avec la clé remplacée par {key}. */
    const val LOGGED_BASE_URL = "https://www.themealdb.com/api/json/v1/{key}/"

    const val ENDPOINT_FILTER = "filter.php"
    const val ENDPOINT_LOOKUP = "lookup.php"
    const val PARAM_INGREDIENT = "i"
    const val PARAM_MEAL_ID = "i"

    /** Délais d'attente de connexion et de lecture d'une réponse. */
    const val CONNECT_TIMEOUT_SECONDS = 10L
    const val READ_TIMEOUT_SECONDS = 15L

    /** Nombre maximal de requêtes en même temps, pour ne pas surcharger le service gratuit. */
    const val MAX_PARALLEL_REQUESTS = 4

    /** Attente avant de réessayer une requête qui a échoué pour une raison temporaire. */
    const val RETRY_DELAY_MILLIS = 500L

    /** Nom d'ingrédient au format attendu par l'API : minuscules, espaces remplacés par des tirets bas. */
    fun ingredientParameter(name: String): String =
        name.trim()
            .lowercase(Locale.ROOT)
            .replace(Regex("\\s+"), "_")
}
