package com.example.mealmatch.data.dto

import com.google.gson.annotations.SerializedName

data class IngredientResponseDto(
    @SerializedName("meals") val meals: List<IngredientDto>?
)
