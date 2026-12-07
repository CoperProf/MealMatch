package com.example.mealmatch.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation

/**
 * Résultat de lecture : une recette favorite avec ses ingrédients, assemblés par Room grâce à @Relation.
 * Room ne garantit pas l'ordre des lignes : il faut les trier par position.
 */
data class FavoriteMealWithIngredients(
    @Embedded
    val meal: FavoriteMealEntity,
    @Relation(
        parentColumn = "meal_id",
        entityColumn = "meal_id"
    )
    val ingredients: List<FavoriteMealIngredientEntity>
)
