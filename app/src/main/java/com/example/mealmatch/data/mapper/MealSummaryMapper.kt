package com.example.mealmatch.data.mapper

import com.example.mealmatch.data.dto.MealSummaryDto
import com.example.mealmatch.domain.model.Meal
import com.example.mealmatch.domain.model.MealSummary

fun MealSummaryDto.toDomain(): MealSummary? {
    val id = idMeal?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val name = strMeal?.trim()?.takeIf { it.isNotEmpty() } ?: return null

    return MealSummary(
        id = id,
        name = name,
        thumbnailUrl = strMealThumb?.trim().orEmpty()
    )
}

@JvmName("summaryDtoListToDomain")
fun List<MealSummaryDto>?.toDomain(): List<MealSummary> =
    this.orEmpty()
        .mapNotNull { it.toDomain() }
        .distinctBy { it.id }

fun Meal.toSummary(): MealSummary =
    MealSummary(
        id = id,
        name = name,
        thumbnailUrl = thumbnailUrl
    )
