package com.example.mealmatch.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/** Table favorite_meal : une ligne par recette favorite (phase 7, 2.2). */
@Entity(tableName = "favorite_meal")
data class FavoriteMealEntity(
    @PrimaryKey
    @ColumnInfo(name = "meal_id")
    val mealId: String,
    @ColumnInfo(name = "name")
    val name: String,
    @ColumnInfo(name = "category")
    val category: String?,
    @ColumnInfo(name = "origin")
    val origin: String?,
    @ColumnInfo(name = "instructions", defaultValue = "")
    val instructions: String,
    /** Adresse d'origine de l'image, sans suffixe de taille (D-067). */
    @ColumnInfo(name = "thumbnail_url")
    val thumbnailUrl: String?,
    @ColumnInfo(name = "saved_at")
    val savedAt: Long
)
