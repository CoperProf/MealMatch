package com.example.mealmatch.data.remote

import kotlinx.serialization.json.JsonObject
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Appels à TheMealDB, déclarés pour Retrofit qui en génère l'implémentation.
 * Les réponses sont lues en JsonObject brut, car le champ « meals » change de forme selon les cas
 * (liste, null, texte) : il est interprété ensuite par MealsPayload.
 */
interface MealApi {

    /** Aperçus des recettes qui contiennent un ingrédient (filter.php?i=...). */
    @GET(ApiConstants.ENDPOINT_FILTER)
    suspend fun filterByIngredient(
        @Query(ApiConstants.PARAM_INGREDIENT) ingredient: String
    ): JsonObject

    /** Recette complète à partir de son identifiant (lookup.php?i=...). */
    @GET(ApiConstants.ENDPOINT_LOOKUP)
    suspend fun lookupMeal(
        @Query(ApiConstants.PARAM_MEAL_ID) mealId: String
    ): JsonObject
}
