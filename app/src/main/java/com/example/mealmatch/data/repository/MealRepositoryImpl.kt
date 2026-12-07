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
 * Implémentation des recettes : interroge TheMealDB et garde les réponses en mémoire pendant la session,
 * pour ne pas refaire les mêmes appels. Une recette en favori s'ouvre aussi sans connexion,
 * car elle est d'abord cherchée dans la base locale.
 */
class MealRepositoryImpl(
    private val remote: MealRemoteDataSource,
    private val favoriteMealDao: FavoriteMealDao
) : MealRepository {

    /** Résultats de filtre déjà obtenus, par nom d'ingrédient envoyé. */
    private val filterCache = ConcurrentHashMap<String, List<MealSummary>>()

    /** Recettes complètes déjà chargées, par identifiant. */
    private val mealCache = ConcurrentHashMap<String, Meal>()

    /** Résultat du cache s'il existe, sinon appel en ligne ; seuls les succès sont mis en cache. */
    override suspend fun findMealsByIngredient(ingredientName: String): DataResult<List<MealSummary>> {
        val cacheKey = ingredientName.trim().lowercase()
        filterCache[cacheKey]?.let { return DataResult.Success(it) }

        val result = remote.filterByIngredient(ingredientName)
        if (result is DataResult.Success) filterCache[cacheKey] = result.value
        return result
    }

    /** Cherche la recette dans l'ordre : cache mémoire, favoris, puis TheMealDB. */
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
