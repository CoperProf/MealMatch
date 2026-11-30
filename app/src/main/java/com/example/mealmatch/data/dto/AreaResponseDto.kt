package com.example.mealmatch.data.dto

import com.google.gson.annotations.SerializedName

data class AreaResponseDto(
    @SerializedName("meals") val meals: List<AreaDto>?
)
