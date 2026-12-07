package com.example.mealmatch.data.remote.mapper

import com.example.mealmatch.data.remote.dto.MealDto
import com.example.mealmatch.data.remote.dto.MealSummaryDto
import com.example.mealmatch.domain.model.Ingredient
import com.example.mealmatch.domain.model.Meal
import com.example.mealmatch.domain.model.MealIngredient
import com.example.mealmatch.domain.model.MealSummary
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

// Conversions des réponses de TheMealDB vers les modèles du domaine.

private val whitespace = Regex("\\s+")
private val windowsLineBreaks = Regex("\\r\\n?")

/** Texte nettoyé : espaces multiples réduits, bords retirés ; vide devient null. */
private fun String?.cleanOrNull(): String? =
    this?.replace(whitespace, " ")?.trim()?.takeIf { it.isNotEmpty() }

/** Identifiant en texte, qu'il soit reçu en texte ou en nombre ; null s'il est absent ou vide. */
private fun JsonPrimitive?.idOrNull(): String? =
    this?.contentOrNull?.trim()?.takeIf { it.isNotEmpty() }

/** Convertit un aperçu de recette. Renvoie null si l'identifiant ou le nom manque : l'élément est ignoré. */
fun MealSummaryDto.toDomain(): MealSummary? {
    val id = idMeal.idOrNull() ?: return null
    val name = strMeal.cleanOrNull() ?: return null
    return MealSummary(
        id = id,
        name = name,
        thumbnailUrl = strMealThumb.cleanOrNull()
    )
}

/**
 * Convertit une recette complète. Renvoie null si l'identifiant ou le nom manque.
 * L'origine prend le pays s'il est donné, sinon la région (strArea).
 */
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

/** Instructions avec des sauts de ligne uniformes ; le texte lui-même n'est pas modifié. */
private fun String?.normalizeInstructions(): String =
    this?.replace(windowsLineBreaks, "\n")?.trim().orEmpty()

/**
 * Construit la liste des ingrédients à partir des 20 emplacements.
 * Tous les emplacements sont parcourus, même après un vide (l'API laisse parfois des trous).
 * Un emplacement sans nom est ignoré, la quantité est gardée telle quelle et l'ordre est conservé.
 * Les doublons restent ici : ils sont fusionnés seulement au calcul du score.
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
