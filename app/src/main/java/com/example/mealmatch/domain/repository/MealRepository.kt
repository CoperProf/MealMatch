package com.example.mealmatch.domain.repository

import com.example.mealmatch.domain.model.DataResult
import com.example.mealmatch.domain.model.Meal
import com.example.mealmatch.domain.model.MealSummary

/** Accès aux recettes, sans connaître leur provenance (phase 4, 3.2). */
interface MealRepository {

    /** Recettes contenant exactement ce nom d'ingrédient (un appel de filtre). */
    suspend fun findMealsByIngredient(ingredientName: String): DataResult<List<MealSummary>>

    /**
     * Recette complète, cherchée dans l'ordre : cache mémoire, favoris, source en ligne (phase 4, 4.4).
     * Success(null) : recette introuvable.
     */
    suspend fun getMeal(mealId: String): DataResult<Meal?>
}
