package com.example.mealmatch.domain

import com.example.mealmatch.domain.model.Ingredient
import com.example.mealmatch.domain.model.IngredientStatus
import com.example.mealmatch.domain.model.MatchScore
import com.example.mealmatch.domain.model.MatchedIngredient
import com.example.mealmatch.domain.model.Meal
import com.example.mealmatch.domain.model.MealMatch
import com.example.mealmatch.domain.model.StapleIngredients

/**
 * Calcul unique du score, utilisé par Résultats et par Détail (phase 5, 5.3).
 * Kotlin pur : testable sans appareil.
 */
object ScoreCalculator {

    /**
     * Statut de chaque ligne et score de la recette.
     * RM-06 : total = ingrédients distincts par clé. RM-07 : possédé = saisi ou présumé.
     * RM-09 : aucun ingrédient exploitable, pas de score.
     */
    fun match(meal: Meal, selected: Collection<Ingredient>): MealMatch {
        val selectedKeys = selected.map { it.key }.toSet()

        val lines = meal.ingredients.map { line ->
            MatchedIngredient(line = line, status = statusOf(line.ingredient, selectedKeys))
        }

        val statusByKey = lines
            .distinctBy { it.line.ingredient.key }
            .associate { it.line.ingredient.key to it.status }
        val total = statusByKey.size
        val owned = statusByKey.values.count { it != IngredientStatus.MISSING }

        return MealMatch(
            meal = meal,
            score = if (total == 0) null else MatchScore(owned = owned, total = total),
            lines = lines
        )
    }

    /** RM-11 : une recette est masquée si aucun de ses ingrédients n'a été saisi (ingrédients de base exclus). */
    fun containsSelectedIngredient(match: MealMatch): Boolean =
        match.lines.any { it.status == IngredientStatus.OWNED }

    /**
     * RM-12 : pourcentage décroissant, puis possédés décroissant, puis catégorie croissante
     * (absente en dernier), puis nom croissant sans tenir compte de la casse.
     */
    val resultOrder: Comparator<MealMatch> =
        compareByDescending<MealMatch> { it.score?.percent ?: 0 }
            .thenByDescending { it.score?.owned ?: 0 }
            .thenBy(nullsLast()) { it.meal.category?.lowercase() }
            .thenBy { it.meal.name.lowercase() }

    private fun statusOf(ingredient: Ingredient, selectedKeys: Set<String>): IngredientStatus =
        when {
            ingredient.key in selectedKeys -> IngredientStatus.OWNED
            StapleIngredients.isStaple(ingredient) -> IngredientStatus.ASSUMED
            else -> IngredientStatus.MISSING
        }
}
