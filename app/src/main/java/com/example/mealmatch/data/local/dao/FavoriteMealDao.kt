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

/**
 * Requêtes Room sur les favoris. Il n'y a pas de mise à jour : un favori est seulement ajouté ou supprimé.
 * Les fonctions qui renvoient un Flow émettent à nouveau à chaque changement de la table.
 */
@Dao
interface FavoriteMealDao {

    /** Tous les favoris avec leurs ingrédients, du plus récent au plus ancien. */
    @Transaction
    @Query("SELECT * FROM favorite_meal ORDER BY saved_at DESC")
    fun observeAll(): Flow<List<FavoriteMealWithIngredients>>

    /** Identifiants des favoris seulement : requête légère pour savoir quels cœurs sont pleins. */
    @Query("SELECT meal_id FROM favorite_meal")
    fun observeIds(): Flow<List<String>>

    /** Un favori et ses ingrédients, ou null s'il n'existe pas. */
    @Transaction
    @Query("SELECT * FROM favorite_meal WHERE meal_id = :mealId LIMIT 1")
    suspend fun getById(mealId: String): FavoriteMealWithIngredients?

    /** Insère la recette ; renvoie -1 si elle existe déjà (elle n'est pas remplacée). */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMeal(meal: FavoriteMealEntity): Long

    /** Insère les lignes d'ingrédients d'une recette. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIngredients(ingredients: List<FavoriteMealIngredientEntity>)

    /**
     * Enregistre une recette et ses ingrédients dans une seule transaction : si l'écriture est
     * interrompue, rien n'est enregistré, et on n'obtient jamais une recette sans ingrédients.
     * Renvoie false si la recette était déjà en favori.
     */
    @Transaction
    suspend fun insertFavorite(favorite: FavoriteMealWithIngredients): Boolean {
        val rowId = insertMeal(favorite.meal)
        if (rowId == -1L) return false
        insertIngredients(favorite.ingredients)
        return true
    }

    /** Supprime un favori ; ses ingrédients sont supprimés automatiquement (clé étrangère en cascade). */
    @Query("DELETE FROM favorite_meal WHERE meal_id = :mealId")
    suspend fun deleteById(mealId: String): Int
}
