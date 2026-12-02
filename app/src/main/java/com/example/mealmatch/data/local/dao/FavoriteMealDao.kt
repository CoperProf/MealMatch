package com.example.mealmatch.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.mealmatch.data.local.entity.FavoriteMealEntity
import com.example.mealmatch.data.local.entity.FavoriteMealIngredientEntity
import com.example.mealmatch.data.local.entity.FavoriteMealWithIngredients
import kotlinx.coroutines.flow.Flow

/** Opérations sur les favoris (phase 7, 5.1). Aucune modification : un favori n'est jamais mis à jour. */
@Dao
interface FavoriteMealDao {

    /** Tous les favoris avec leurs lignes, du plus récent au plus ancien (RM-20). */
    @Transaction
    @Query("SELECT * FROM favorite_meal ORDER BY saved_at DESC")
    fun observeAll(): Flow<List<FavoriteMealWithIngredients>>

    /** Identifiants des favoris : un seul flux pour tous les cœurs (phase 7, 5.2). */
    @Query("SELECT meal_id FROM favorite_meal")
    fun observeIds(): Flow<List<String>>

    @Transaction
    @Query("SELECT * FROM favorite_meal WHERE meal_id = :mealId LIMIT 1")
    suspend fun getById(mealId: String): FavoriteMealWithIngredients?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMeal(meal: FavoriteMealEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIngredients(ingredients: List<FavoriteMealIngredientEntity>)

    /**
     * Écriture d'un favori dans une transaction (phase 7, 3.2) : si l'application est interrompue,
     * rien n'est enregistré. Renvoie false si la recette était déjà en favori.
     */
    @Transaction
    suspend fun insertFavorite(favorite: FavoriteMealWithIngredients): Boolean {
        val rowId = insertMeal(favorite.meal)
        if (rowId == -1L) return false
        insertIngredients(favorite.ingredients)
        return true
    }

    /** Les lignes d'ingrédients sont supprimées en cascade. */
    @Query("DELETE FROM favorite_meal WHERE meal_id = :mealId")
    suspend fun deleteById(mealId: String): Int
}
