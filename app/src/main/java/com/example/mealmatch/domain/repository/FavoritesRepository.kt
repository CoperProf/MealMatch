package com.example.mealmatch.domain.repository

import com.example.mealmatch.domain.model.FavoriteMeal
import com.example.mealmatch.domain.model.Meal
import kotlinx.coroutines.flow.Flow

/**
 * Accès aux favoris enregistrés sur l'appareil.
 * Interface du domaine : les ViewModels ne savent pas que les favoris sont dans une base Room.
 */
interface FavoritesRepository {

    /** Favoris du plus récent au plus ancien, mis à jour à chaque changement. Si la base est illisible : liste vide. */
    fun observeFavorites(): Flow<List<FavoriteMeal>>

    /** Identifiants des favoris : suffit pour savoir si un cœur doit être plein, sans charger les recettes. */
    fun observeFavoriteIds(): Flow<Set<String>>

    /** Un favori par son identifiant, ou null s'il n'existe pas ou en cas d'erreur. */
    suspend fun getFavorite(mealId: String): FavoriteMeal?

    /** Enregistre une recette en favori. Renvoie false si l'écriture a échoué. */
    suspend fun add(meal: Meal, savedAt: Long): Boolean

    /** Retire un favori. Renvoie false si la suppression a échoué. */
    suspend fun remove(mealId: String): Boolean
}
