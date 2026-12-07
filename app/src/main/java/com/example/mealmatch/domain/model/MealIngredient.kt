package com.example.mealmatch.domain.model

/** Une ligne de recette : un ingrédient et sa quantité, en texte libre (« 200g », « 1 pinch »...). */
data class MealIngredient(
    val ingredient: Ingredient,
    val measure: String
)
