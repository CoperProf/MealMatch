package com.example.mealmatch.domain

import com.example.mealmatch.domain.model.Ingredient
import com.example.mealmatch.domain.model.IngredientStatus
import com.example.mealmatch.domain.model.MatchScore
import com.example.mealmatch.domain.model.MatchedIngredient
import com.example.mealmatch.domain.model.Meal
import com.example.mealmatch.domain.model.MealMatch
import com.example.mealmatch.domain.model.StapleIngredients

/**
 * Calcule le score de compatibilité entre une recette et les ingrédients de l'utilisateur.
 *
 * C'est la fonctionnalité personnelle de l'application. Le même calcul sert à la liste des résultats
 * et à l'écran de détail, pour que les deux affichent toujours le même chiffre.
 * Kotlin pur, sans dépendance Android : testable directement avec JUnit.
 */
object ScoreCalculator {

    /**
     * Donne le statut de chaque ligne de la recette (possédé, présumé ou manquant) et son score.
     *
     * - Le total compte les ingrédients distincts : un ingrédient cité deux fois ne compte qu'une fois.
     * - Un ingrédient est possédé s'il a été saisi, ou s'il fait partie des ingrédients de base
     *   (eau, sel, poivre, huile) que tout le monde a chez soi.
     * - Une recette sans aucun ingrédient n'a pas de score (score à null).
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

    /**
     * Vrai si la recette contient au moins un ingrédient saisi par l'utilisateur.
     * Les ingrédients de base ne suffisent pas : sinon, toutes les recettes salées sortiraient.
     */
    fun containsSelectedIngredient(match: MealMatch): Boolean =
        match.lines.any { it.status == IngredientStatus.OWNED }

    /**
     * Ordre d'affichage des résultats : meilleur pourcentage d'abord ; à égalité, la recette où l'on
     * possède le plus d'ingrédients ; puis par catégorie (recettes sans catégorie à la fin) ;
     * enfin par nom, sans tenir compte des majuscules. L'ordre est donc toujours le même.
     */
    val resultOrder: Comparator<MealMatch> =
        compareByDescending<MealMatch> { it.score?.percent ?: 0 }
            .thenByDescending { it.score?.owned ?: 0 }
            .thenBy(nullsLast()) { it.meal.category?.lowercase() }
            .thenBy { it.meal.name.lowercase() }

    /** Statut d'un ingrédient : saisi en priorité, puis ingrédient de base, sinon manquant. */
    private fun statusOf(ingredient: Ingredient, selectedKeys: Set<String>): IngredientStatus =
        when {
            ingredient.key in selectedKeys -> IngredientStatus.OWNED
            StapleIngredients.isStaple(ingredient) -> IngredientStatus.ASSUMED
            else -> IngredientStatus.MISSING
        }
}
