package com.example.mealmatch.domain.model

enum class SortOrder {
    COMPATIBILITY_DESC,
    COMPATIBILITY_ASC,
    NAME_ASC,
    NAME_DESC;

    companion object {
        fun fromName(value: String?): SortOrder =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: COMPATIBILITY_DESC
    }
}
