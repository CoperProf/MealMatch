package com.example.mealmatch.domain.repository

import com.example.mealmatch.domain.model.FavoriteMeal
import com.example.mealmatch.domain.model.Meal
import kotlinx.coroutines.flow.Flow

/** Favoris conservés sur l'appareil (phase 7, 5.1). */
interface FavoritesRepository {

    /** Du plus récent au plus ancien. Lecture impossible : liste vide (phase 7, 8.7). */
    fun observeFavorites(): Flow<List<FavoriteMeal>>

    /** Un seul flux d'identifiants pour tous les cœurs (phase 7, 5.2). */
    fun observeFavoriteIds(): Flow<Set<String>>

    suspend fun getFavorite(mealId: String): FavoriteMeal?

    /** Ajout immédiat (RM-18). Renvoie false si l'écriture a échoué. */
    suspend fun add(meal: Meal, savedAt: Long): Boolean

    /** Retrait après confirmation (D-081). Renvoie false si la suppression a échoué. */
    suspend fun remove(mealId: String): Boolean
}
