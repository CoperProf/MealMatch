package com.example.mealmatch.domain.model

data class MealIngredient(
    val name: String,
    val measure: String
) {
    val imageUrl: String
        get() = "https://www.themealdb.com/images/ingredients/${name.trim().replace(" ", "%20")}-Small.png"
}
