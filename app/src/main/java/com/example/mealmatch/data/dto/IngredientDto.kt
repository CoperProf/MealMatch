package com.example.mealmatch.data.dto

import com.google.gson.annotations.SerializedName

data class IngredientDto(
    @SerializedName("idIngredient") val idIngredient: String?,
    @SerializedName("strIngredient") val strIngredient: String?,
    @SerializedName("strDescription") val strDescription: String?,
    @SerializedName("strType") val strType: String?
)
