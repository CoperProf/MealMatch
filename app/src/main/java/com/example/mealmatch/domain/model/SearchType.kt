package com.example.mealmatch.domain.model

enum class SearchType {
    NAME,
    INGREDIENTS,
    CATEGORY,
    AREA;

    companion object {
        fun fromName(value: String?): SearchType =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: NAME
    }
}
