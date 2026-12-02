package com.example.mealmatch.data.remote

import kotlinx.serialization.json.JsonObject
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Points d'accès TheMealDB utilisés par l'application (phase 6, 2.1).
 * Les réponses sont lues en JsonObject : le champ « meals » n'a pas toujours la même forme (3.5).
 */
interface MealApi {

    @GET(ApiConstants.ENDPOINT_FILTER)
    suspend fun filterByIngredient(
        @Query(ApiConstants.PARAM_INGREDIENT) ingredient: String
    ): JsonObject

    @GET(ApiConstants.ENDPOINT_LOOKUP)
    suspend fun lookupMeal(
        @Query(ApiConstants.PARAM_MEAL_ID) mealId: String
    ): JsonObject
}
