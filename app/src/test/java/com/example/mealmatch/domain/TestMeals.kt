package com.example.mealmatch.domain

import com.example.mealmatch.domain.model.Ingredient
import com.example.mealmatch.domain.model.Meal
import com.example.mealmatch.domain.model.MealIngredient

/** Fabrique de recettes de test (recettes inventées pour les cas de calcul). */
fun testMeal(
    id: String,
    vararg ingredientNames: String,
    name: String = "Meal $id",
    category: String? = "Dessert"
): Meal =
    Meal(
        id = id,
        name = name,
        category = category,
        origin = null,
        instructions = "",
        thumbnailUrl = null,
        ingredients = ingredientNames.map { MealIngredient(Ingredient(it), measure = "1") }
    )

fun ingredients(vararg names: String): List<Ingredient> = names.map { Ingredient(it) }
