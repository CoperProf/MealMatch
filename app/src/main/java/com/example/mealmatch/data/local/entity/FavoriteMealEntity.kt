package com.example.mealmatch.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Table favorite_meal : une ligne par recette favorite.
 * Les ingrédients sont dans une table à part, car une recette en a un nombre variable.
 */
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
    /** Adresse de l'image sans suffixe de taille : la taille est choisie à l'affichage. */
    @ColumnInfo(name = "thumbnail_url")
    val thumbnailUrl: String?,
    /** Date d'ajout en millisecondes, pour trier du plus récent au plus ancien. */
    @ColumnInfo(name = "saved_at")
    val savedAt: Long
)
