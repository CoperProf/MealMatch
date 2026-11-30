package com.example.mealmatch.domain.model

/** Résultat du filtre par ingrédient : existe seulement pendant une recherche. */
data class MealSummary(
    val id: String,
    val name: String,
    val thumbnailUrl: String?
)
