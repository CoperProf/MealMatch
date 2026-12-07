package com.example.mealmatch.data.repository

import android.util.Log
import com.example.mealmatch.BuildConfig
import com.example.mealmatch.data.local.dao.FavoriteMealDao
import com.example.mealmatch.data.local.mapper.toDomain
import com.example.mealmatch.data.local.mapper.toEntity
import com.example.mealmatch.domain.model.FavoriteMeal
import com.example.mealmatch.domain.model.Meal
import com.example.mealmatch.domain.repository.FavoritesRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Implémentation des favoris avec Room. Toute erreur de base est journalisée et remplacée par une
 * valeur neutre (liste vide, false, null) : un problème de stockage ne fait jamais planter l'application.
 */
class FavoritesRepositoryImpl(
    private val dao: FavoriteMealDao
) : FavoritesRepository {

    override fun observeFavorites(): Flow<List<FavoriteMeal>> =
        dao.observeAll()
            .map { rows -> rows.map { it.toDomain() } }
            .catch { error ->
                log("Favorites read failed", error)
                emit(emptyList())
            }

    override fun observeFavoriteIds(): Flow<Set<String>> =
        dao.observeIds()
            .map { ids -> ids.toSet() }
            .catch { error ->
                log("Favorite ids read failed", error)
                emit(emptySet())
            }

    override suspend fun getFavorite(mealId: String): FavoriteMeal? =
        safely { dao.getById(mealId)?.toDomain() }

    // Écritures non annulables : si l'utilisateur quitte l'écran juste après avoir touché le cœur,
    // l'ajout ou la suppression va quand même jusqu'au bout.
    override suspend fun add(meal: Meal, savedAt: Long): Boolean = withContext(NonCancellable) {
        safely {
            dao.insertFavorite(FavoriteMeal(meal = meal, savedAt = savedAt).toEntity())
            true
        } ?: false
    }

    override suspend fun remove(mealId: String): Boolean = withContext(NonCancellable) {
        safely {
            dao.deleteById(mealId)
            true
        } ?: false
    }

    /** Exécute une opération de base ; renvoie null en cas d'erreur (l'annulation est relancée normalement). */
    private suspend fun <T> safely(block: suspend () -> T): T? =
        try {
            block()
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (error: Exception) {
            log("Favorites operation failed", error)
            null
        }

    /** Écrit l'erreur dans le journal, en débogage seulement. */
    private fun log(message: String, error: Throwable) {
        if (BuildConfig.DEBUG) Log.w(TAG, message, error)
    }

    private companion object {
        const val TAG = "FavoritesRepository"
    }
}
