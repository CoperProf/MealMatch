package com.example.mealmatch.data.dto

import com.google.gson.annotations.SerializedName

data class MealSummaryDto(
    @SerializedName("idMeal") val idMeal: String?,
    @SerializedName("strMeal") val strMeal: String?,
    @SerializedName("strMealThumb") val strMealThumb: String?
)
