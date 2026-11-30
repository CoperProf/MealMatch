package com.example.mealmatch.data.mapper

import com.example.mealmatch.data.dto.IngredientDto

fun IngredientDto.toIngredientName(): String? =
    strIngredient?.trim()?.takeIf { it.isNotEmpty() }

fun List<IngredientDto>?.toIngredientNames(): List<String> =
    this.orEmpty()
        .mapNotNull { it.toIngredientName() }
        .distinctBy { it.lowercase() }
        .sortedBy { it.lowercase() }
