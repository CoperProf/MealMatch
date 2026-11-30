package com.example.mealmatch.domain.model

data class MealFilter(
    val category: String? = null,
    val area: String? = null,
    val minCompatibility: Int = 0,
    val onlyComplete: Boolean = false,
    val sortOrder: SortOrder = SortOrder.COMPATIBILITY_DESC
) {
    val activeCount: Int
        get() = listOf(
            category != null,
            area != null,
            minCompatibility > 0,
            onlyComplete
        ).count { it }

    val isActive: Boolean
        get() = activeCount > 0

    companion object {
        val DEFAULT = MealFilter()
    }
}
