package com.example.mealmatch.domain.model

/**
 * Copie complète d'une recette, consultable sans connexion (RM-19).
 * savedAt : millisecondes depuis 1970, sert au tri du plus récent au plus ancien.
 */
data class FavoriteMeal(
    val meal: Meal,
    val savedAt: Long
)
