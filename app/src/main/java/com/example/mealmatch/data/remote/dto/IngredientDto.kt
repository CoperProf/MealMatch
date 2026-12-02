package com.example.mealmatch.data.remote.dto

import kotlinx.serialization.Serializable

/**
 * Un élément de la liste des ingrédients de la source (list.php?i=list, phase 6, 3.4).
 * Seul le nom est conservé. Le fichier local du catalogue garde la même forme.
 */
@Serializable
data class IngredientDto(
    val strIngredient: String? = null
)

/** Réponse de la liste des ingrédients, et forme du fichier local du catalogue. */
@Serializable
data class IngredientListDto(
    val meals: List<IngredientDto>? = null
)
