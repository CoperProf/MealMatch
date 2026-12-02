package com.example.mealmatch.data.remote.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonPrimitive

/**
 * Un élément de la réponse du filtre (phase 6, 3.2).
 * idMeal peut être un texte ou un nombre : il est lu comme une valeur JSON brute.
 */
@Serializable
data class MealSummaryDto(
    val idMeal: JsonPrimitive? = null,
    val strMeal: String? = null,
    val strMealThumb: String? = null,
    val strArea: String? = null,
    val strCountry: String? = null
)
