package com.example.mealmatch.data.dto

import com.google.gson.annotations.SerializedName

data class CategoryResponseDto(
    @SerializedName("categories") val categories: List<CategoryDto>?
)
