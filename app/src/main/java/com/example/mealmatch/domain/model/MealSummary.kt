package com.example.mealmatch.domain.model

/**
 * Aperçu d'une recette renvoyé par le filtre de TheMealDB : seulement l'identifiant, le nom et l'image.
 * Sert à choisir les recettes dont on chargera ensuite le détail complet.
 */
data class MealSummary(
    val id: String,
    val name: String,
    val thumbnailUrl: String?
)
