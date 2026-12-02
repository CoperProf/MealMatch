package com.example.mealmatch.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation

/** Objet de lecture : une recette favorite et ses lignes (phase 7, 3.1). L'ordre n'est pas garanti. */
data class FavoriteMealWithIngredients(
    @Embedded
    val meal: FavoriteMealEntity,
    @Relation(
        parentColumn = "meal_id",
        entityColumn = "meal_id"
    )
    val ingredients: List<FavoriteMealIngredientEntity>
)
