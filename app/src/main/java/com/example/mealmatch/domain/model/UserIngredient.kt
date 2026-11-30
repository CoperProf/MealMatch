package com.example.mealmatch.domain.model

data class UserIngredient(
    val id: Long = 0L,
    val name: String,
    val addedAt: Long = System.currentTimeMillis()
)
