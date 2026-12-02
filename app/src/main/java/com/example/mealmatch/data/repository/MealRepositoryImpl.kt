package com.example.mealmatch.data.repository

import com.example.mealmatch.data.local.dao.FavoriteMealDao
import com.example.mealmatch.data.local.mapper.toDomain
import com.example.mealmatch.data.remote.MealRemoteDataSource
import com.example.mealmatch.domain.model.DataResult
import com.example.mealmatch.domain.model.Meal
import com.example.mealmatch.domain.model.MealSummary
import com.example.mealmatch.domain.repository.MealRepository
import java.util.concurrent.ConcurrentHashMap

/**
 * Recettes : source en ligne avec deux caches mémoire pour la session (phase 6, 2.6),
 * et repli sur les favoris pour ouvrir un Détail sans connexion (phase 7, 8.5).
 */
class MealRepositoryImpl(
    private val remote: MealRemoteDataSource,
    private val favoriteMealDao: FavoriteMealDao
) : MealRepository {

    /** Résultats de filtre déjà obtenus, par nom d'ingrédient envoyé. */
    private val filterCache = ConcurrentHashMap<String, List<MealSummary>>()

    /** Recettes complètes déjà chargées, par identifiant. */
    private val mealCache = ConcurrentHashMap<String, Meal>()

    override suspend fun findMealsByIngredient(ingredientName: String): DataResult<List<MealSummary>> {
        val cacheKey = ingredientName.trim().lowercase()
        filterCache[cacheKey]?.let { return DataResult.Success(it) }

        val result = remote.filterByIngredient(ingredientName)
        if (result is DataResult.Success) filterCache[cacheKey] = result.value
        return result
    }

    override suspend fun getMeal(mealId: String): DataResult<Meal?> {
        // 1. Cache mémoire de la session.
        mealCache[mealId]?.let { return DataResult.Success(it) }

        // 2. Favoris dans la base locale : fonctionne sans connexion.
        val favorite = runCatching { favoriteMealDao.getById(mealId) }.getOrNull()
        if (favorite != null) {
            val meal = favorite.toDomain().meal
            mealCache[mealId] = meal
            return DataResult.Success(meal)
        }

        // 3. Source en ligne, puis mise en cache.
        val result = remote.lookupMeal(mealId)
        if (result is DataResult.Success) {
            result.value?.let { mealCache[mealId] = it }
        }
        return result
    }
}
