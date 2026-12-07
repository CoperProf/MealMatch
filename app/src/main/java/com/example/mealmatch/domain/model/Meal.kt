package com.example.mealmatch.domain.model

/**
 * Une recette complète, telle que l'application l'utilise.
 * Elle ne contient ni score ni statut de favori : ces informations dépendent de l'utilisateur
 * et sont calculées à part.
 *
 * @property origin pays ou région d'origine, si TheMealDB le donne
 * @property thumbnailUrl adresse de l'image, sans suffixe de taille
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
        /** TheMealDB fournit au plus 20 lignes d'ingrédients par recette. */
        const val MAX_INGREDIENT_LINES = 20
    }
}
