package com.example.mealmatch.data.remote.mapper

import com.example.mealmatch.data.remote.dto.MealDto
import com.example.mealmatch.data.remote.dto.MealSummaryDto
import com.example.mealmatch.domain.model.Ingredient
import com.example.mealmatch.domain.model.Meal
import com.example.mealmatch.domain.model.MealIngredient
import com.example.mealmatch.domain.model.MealSummary
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

private val whitespace = Regex("\\s+")
private val windowsLineBreaks = Regex("\\r\\n?")

/** Texte nettoyé : espaces multiples réduits, bords retirés ; vide devient null. */
private fun String?.cleanOrNull(): String? =
    this?.replace(whitespace, " ")?.trim()?.takeIf { it.isNotEmpty() }

private fun JsonPrimitive?.idOrNull(): String? =
    this?.contentOrNull?.trim()?.takeIf { it.isNotEmpty() }

/** Filtre vers MealSummary (phase 6, 4.1). Élément écarté si l'identifiant ou le nom manque. */
fun MealSummaryDto.toDomain(): MealSummary? {
    val id = idMeal.idOrNull() ?: return null
    val name = strMeal.cleanOrNull() ?: return null
    return MealSummary(
        id = id,
        name = name,
        thumbnailUrl = strMealThumb.cleanOrNull()
    )
}

/** Détail vers Meal (phase 6, 4.2). Recette écartée si l'identifiant ou le nom manque. */
fun MealDto.toDomain(): Meal? {
    val id = idMeal.idOrNull() ?: return null
    val name = strMeal.cleanOrNull() ?: return null
    return Meal(
        id = id,
        name = name,
        category = strCategory.cleanOrNull(),
        origin = strCountry.cleanOrNull() ?: strArea.cleanOrNull(),
        instructions = strInstructions.normalizeInstructions(),
        thumbnailUrl = strMealThumb.cleanOrNull(),
        ingredients = toIngredientLines()
    )
}

/** Sauts de ligne normalisés, texte jamais réécrit (phase 6, 4.5). */
private fun String?.normalizeInstructions(): String =
    this?.replace(windowsLineBreaks, "\n")?.trim().orEmpty()

/**
 * Lignes d'ingrédients (phase 6, 4.3) : les 20 emplacements sont parcourus sans s'arrêter
 * au premier vide, une ligne sans nom est ignorée (RM-03), la quantité est gardée telle quelle,
 * l'ordre d'origine est conservé et les doublons restent (dédoublonnage au calcul du score).
 */
private fun MealDto.toIngredientLines(): List<MealIngredient> =
    ingredientSlots()
        .mapNotNull { (name, measure) ->
            val cleanName = name.cleanOrNull() ?: return@mapNotNull null
            MealIngredient(
                ingredient = Ingredient(cleanName),
                measure = measure.cleanOrNull().orEmpty()
            )
        }
        .take(Meal.MAX_INGREDIENT_LINES)
