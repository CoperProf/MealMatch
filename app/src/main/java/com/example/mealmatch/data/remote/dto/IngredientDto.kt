package com.example.mealmatch.data.remote.dto

import kotlinx.serialization.Serializable

/**
 * Un ingrédient de la liste complète de TheMealDB (list.php?i=list). Seul le nom est utilisé.
 * Le fichier ingredient_catalog.json fourni avec l'application a exactement ce format.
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
