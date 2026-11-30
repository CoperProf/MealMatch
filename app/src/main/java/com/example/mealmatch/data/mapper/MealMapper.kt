package com.example.mealmatch.data.mapper

import com.example.mealmatch.data.dto.MealDto
import com.example.mealmatch.domain.model.Meal
import com.example.mealmatch.domain.model.MealIngredient

fun MealDto.toDomain(): Meal? {
    val id = idMeal?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val name = strMeal?.trim()?.takeIf { it.isNotEmpty() } ?: return null

    return Meal(
        id = id,
        name = name,
        category = strCategory.cleanOrNull(),
        area = strArea.cleanOrNull(),
        instructions = strInstructions?.trim().orEmpty(),
        thumbnailUrl = strMealThumb?.trim().orEmpty(),
        tags = strTags
            ?.split(",")
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            .orEmpty(),
        youtubeUrl = strYoutube.cleanOrNull(),
        sourceUrl = strSource.cleanOrNull(),
        ingredients = extractIngredients()
    )
}

fun List<MealDto>?.toDomain(): List<Meal> =
    this.orEmpty().mapNotNull { it.toDomain() }

private fun MealDto.extractIngredients(): List<MealIngredient> =
    ingredientPairs()
        .mapNotNull { (ingredient, measure) ->
            val ingredientName = ingredient?.trim()?.takeIf { it.isNotEmpty() }
                ?: return@mapNotNull null
            MealIngredient(
                name = ingredientName,
                measure = measure?.trim().orEmpty()
            )
        }
        .distinctBy { it.name.lowercase() }

private fun String?.cleanOrNull(): String? =
    this?.trim()?.takeIf { it.isNotEmpty() && !it.equals("null", ignoreCase = true) }
