package com.example.mealmatch.domain.model

import kotlin.math.roundToInt

data class Compatibility(
    val matchedIngredients: List<String>,
    val missingIngredients: List<String>
) {
    val matchedCount: Int
        get() = matchedIngredients.size

    val totalCount: Int
        get() = matchedIngredients.size + missingIngredients.size

    val percentage: Int
        get() = if (totalCount == 0) 0 else (matchedCount * 100f / totalCount).roundToInt()

    val level: CompatibilityLevel
        get() = CompatibilityLevel.fromPercentage(percentage)

    val isComplete: Boolean
        get() = totalCount > 0 && missingIngredients.isEmpty()

    companion object {
        val EMPTY = Compatibility(emptyList(), emptyList())
    }
}

enum class CompatibilityLevel(val minPercentage: Int) {
    EXCELLENT(80),
    GOOD(60),
    MEDIUM(40),
    LOW(0);

    companion object {
        fun fromPercentage(percentage: Int): CompatibilityLevel =
            entries.first { percentage.coerceIn(0, 100) >= it.minPercentage }
    }
}
