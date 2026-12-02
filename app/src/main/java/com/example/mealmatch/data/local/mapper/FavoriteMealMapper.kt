package com.example.mealmatch.data.local.mapper

import com.example.mealmatch.data.local.entity.FavoriteMealEntity
import com.example.mealmatch.data.local.entity.FavoriteMealIngredientEntity
import com.example.mealmatch.data.local.entity.FavoriteMealWithIngredients
import com.example.mealmatch.domain.model.FavoriteMeal
import com.example.mealmatch.domain.model.Ingredient
import com.example.mealmatch.domain.model.Meal
import com.example.mealmatch.domain.model.MealIngredient

/** Domaine vers base : une recette et une ligne par ingrédient, numérotées dans l'ordre (phase 7, 4.1). */
fun FavoriteMeal.toEntity(): FavoriteMealWithIngredients =
    FavoriteMealWithIngredients(
        meal = FavoriteMealEntity(
            mealId = meal.id,
            name = meal.name,
            category = meal.category,
            origin = meal.origin,
            instructions = meal.instructions,
            thumbnailUrl = meal.thumbnailUrl,
            savedAt = savedAt
        ),
        ingredients = meal.ingredients.mapIndexed { position, line ->
            FavoriteMealIngredientEntity(
                mealId = meal.id,
                position = position,
                name = line.ingredient.name,
                measure = line.measure
            )
        }
    )

/**
 * Base vers domaine : lignes triées par position (R-50), Ingredient reconstruit,
 * donc clé de correspondance recalculée avec la règle en vigueur.
 */
fun FavoriteMealWithIngredients.toDomain(): FavoriteMeal =
    FavoriteMeal(
        meal = Meal(
            id = meal.mealId,
            name = meal.name,
            category = meal.category?.takeIf { it.isNotBlank() },
            origin = meal.origin?.takeIf { it.isNotBlank() },
            instructions = meal.instructions,
            thumbnailUrl = meal.thumbnailUrl?.takeIf { it.isNotBlank() },
            ingredients = ingredients
                .sortedBy { it.position }
                .map { line ->
                    MealIngredient(
                        ingredient = Ingredient(line.name),
                        measure = line.measure
                    )
                }
        ),
        savedAt = meal.savedAt
    )
