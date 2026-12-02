package com.example.mealmatch.domain.model

/** Une ligne de recette : un ingrédient et sa quantité telle que la source la donne. */
data class MealIngredient(
    val ingredient: Ingredient,
    val measure: String
)
