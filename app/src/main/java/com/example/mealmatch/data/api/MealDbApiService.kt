package com.example.mealmatch.data.api

import com.example.mealmatch.data.dto.AreaResponseDto
import com.example.mealmatch.data.dto.CategoryResponseDto
import com.example.mealmatch.data.dto.IngredientResponseDto
import com.example.mealmatch.data.dto.MealResponseDto
import com.example.mealmatch.data.dto.MealSummaryResponseDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface MealDbApiService {

    @GET(ApiConstants.ENDPOINT_SEARCH)
    suspend fun searchMealsByName(
        @Query(ApiConstants.PARAM_SEARCH_NAME) name: String
    ): Response<MealResponseDto>

    @GET(ApiConstants.ENDPOINT_SEARCH)
    suspend fun searchMealsByFirstLetter(
        @Query(ApiConstants.PARAM_SEARCH_FIRST_LETTER) letter: String
    ): Response<MealResponseDto>

    @GET(ApiConstants.ENDPOINT_LOOKUP)
    suspend fun getMealById(
        @Query(ApiConstants.PARAM_LOOKUP_ID) id: String
    ): Response<MealResponseDto>

    @GET(ApiConstants.ENDPOINT_RANDOM)
    suspend fun getRandomMeal(): Response<MealResponseDto>

    @GET(ApiConstants.ENDPOINT_FILTER)
    suspend fun filterByIngredient(
        @Query(ApiConstants.PARAM_FILTER_INGREDIENT) ingredient: String
    ): Response<MealSummaryResponseDto>

    @GET(ApiConstants.ENDPOINT_FILTER)
    suspend fun filterByCategory(
        @Query(ApiConstants.PARAM_FILTER_CATEGORY) category: String
    ): Response<MealSummaryResponseDto>

    @GET(ApiConstants.ENDPOINT_FILTER)
    suspend fun filterByArea(
        @Query(ApiConstants.PARAM_FILTER_AREA) area: String
    ): Response<MealSummaryResponseDto>

    @GET(ApiConstants.ENDPOINT_CATEGORIES)
    suspend fun getCategories(): Response<CategoryResponseDto>

    @GET(ApiConstants.ENDPOINT_LIST)
    suspend fun getAreas(
        @Query(ApiConstants.PARAM_LIST_AREAS) list: String = ApiConstants.LIST_VALUE
    ): Response<AreaResponseDto>

    @GET(ApiConstants.ENDPOINT_LIST)
    suspend fun getIngredients(
        @Query(ApiConstants.PARAM_LIST_INGREDIENTS) list: String = ApiConstants.LIST_VALUE
    ): Response<IngredientResponseDto>
}
