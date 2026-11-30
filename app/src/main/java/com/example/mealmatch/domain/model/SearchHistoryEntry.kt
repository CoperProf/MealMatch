package com.example.mealmatch.domain.model

data class SearchHistoryEntry(
    val id: Long = 0L,
    val query: String,
    val type: SearchType,
    val resultCount: Int,
    val timestamp: Long = System.currentTimeMillis()
)
