package com.example.mealmatch.data.remote.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonPrimitive

/**
 * Aperçu de recette renvoyé par le filtre (filter.php).
 * idMeal est lu comme valeur JSON brute, car l'API l'envoie tantôt en texte, tantôt en nombre.
 */
@Serializable
data class MealSummaryDto(
    val idMeal: JsonPrimitive? = null,
    val strMeal: String? = null,
    val strMealThumb: String? = null,
    val strArea: String? = null,
    val strCountry: String? = null
)
