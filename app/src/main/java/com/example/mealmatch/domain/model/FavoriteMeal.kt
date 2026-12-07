package com.example.mealmatch.domain.model

/**
 * Recette enregistrée en favori.
 * La recette est copiée en entier dans la base locale, pour être consultable sans connexion.
 *
 * @property savedAt date d'enregistrement en millisecondes depuis 1970 ; sert à trier du plus récent
 * au plus ancien, et à remettre un favori à sa place après « Undo ».
 */
data class FavoriteMeal(
    val meal: Meal,
    val savedAt: Long
)
