package com.example.mealmatch.domain.model

/**
 * Une recette complète, immuable (phase 5, section 3.1).
 * Ne connaît ni le score, ni le statut de favori, ni la base, ni le réseau.
 */
data class Meal(
    val id: String,
    val name: String,
    val category: String?,
    val origin: String?,
    val instructions: String,
    val thumbnailUrl: String?,
    val ingredients: List<MealIngredient>
) {
    companion object {
        /** RM-04 : une recette contient au plus 20 lignes d'ingrédients. */
        const val MAX_INGREDIENT_LINES = 20
    }
}
