package com.example.mealmatch.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey

/**
 * Table favorite_meal_ingredient : une ligne par ingrédient d'une recette favorite.
 * La clé primaire combine la recette et la position, car un même ingrédient peut apparaître
 * deux fois dans une recette. Supprimer la recette supprime ses lignes (cascade).
 */
@Entity(
    tableName = "favorite_meal_ingredient",
    primaryKeys = ["meal_id", "position"],
    foreignKeys = [
        ForeignKey(
            entity = FavoriteMealEntity::class,
            parentColumns = ["meal_id"],
            childColumns = ["meal_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class FavoriteMealIngredientEntity(
    @ColumnInfo(name = "meal_id")
    val mealId: String,
    /** Rang dans la recette, de 0 à 19 : permet de rendre les ingrédients dans l'ordre d'origine. */
    @ColumnInfo(name = "position")
    val position: Int,
    @ColumnInfo(name = "name")
    val name: String,
    @ColumnInfo(name = "measure", defaultValue = "")
    val measure: String
)
