package com.example.mealmatch.domain.model

data class ScoredMeal(
    val meal: Meal,
    val compatibility: Compatibility
) {
    val id: String
        get() = meal.id

    val name: String
        get() = meal.name

    val thumbnailUrl: String
        get() = meal.thumbnailUrl

    val percentage: Int
        get() = compatibility.percentage
}
