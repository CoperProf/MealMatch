package com.example.mealmatch.data.local.mapper

import com.example.mealmatch.data.local.entity.FavoriteMealEntity
import com.example.mealmatch.data.local.entity.FavoriteMealIngredientEntity
import com.example.mealmatch.data.local.entity.FavoriteMealWithIngredients
import com.example.mealmatch.domain.model.FavoriteMeal
import com.example.mealmatch.domain.model.Ingredient
import com.example.mealmatch.domain.model.Meal
import com.example.mealmatch.domain.model.MealIngredient

/** Convertit un favori du domaine en lignes de base : la recette, puis une ligne numérotée par ingrédient. */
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
 * Convertit les lignes de base en favori du domaine.
 * Les ingrédients sont triés par position, et leur clé est recalculée : si la règle de calcul change
 * dans une nouvelle version, les anciens favoris en profitent aussi.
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
