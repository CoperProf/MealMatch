package com.example.mealmatch.data.dto

import com.google.gson.annotations.SerializedName

data class MealSummaryResponseDto(
    @SerializedName("meals") val meals: List<MealSummaryDto>?
)
