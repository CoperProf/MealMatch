package com.example.mealmatch.domain.repository

import com.example.mealmatch.domain.model.DataResult
import com.example.mealmatch.domain.model.Meal
import com.example.mealmatch.domain.model.MealSummary

/** Accès aux recettes. Le domaine ne sait pas si elles viennent du réseau, d'un cache ou de la base locale. */
interface MealRepository {

    /** Aperçus des recettes qui contiennent exactement ce nom d'ingrédient. */
    suspend fun findMealsByIngredient(ingredientName: String): DataResult<List<MealSummary>>

    /**
     * Recette complète, cherchée d'abord en mémoire, puis dans les favoris, puis en ligne.
     * Success(null) signifie que la recette n'existe pas.
     */
    suspend fun getMeal(mealId: String): DataResult<Meal?>
}
