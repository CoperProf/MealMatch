package com.example.mealmatch.data.remote

import android.util.Log
import com.example.mealmatch.BuildConfig
import com.example.mealmatch.data.remote.dto.MealDto
import com.example.mealmatch.data.remote.dto.MealSummaryDto
import com.example.mealmatch.data.remote.mapper.toDomain
import com.example.mealmatch.domain.model.DataResult
import com.example.mealmatch.domain.model.DomainError
import com.example.mealmatch.domain.model.Meal
import com.example.mealmatch.domain.model.MealSummary
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.decodeFromJsonElement

/**
 * Accès à TheMealDB : fait les appels, interprète le champ « meals », convertit les DTO en modèles
 * du domaine et traduit les erreurs. Les DTO ne sortent jamais de cette classe : le reste de
 * l'application ne dépend pas du format de l'API.
 */
class MealRemoteDataSource(
    private val api: MealApi,
    private val json: Json
) {

    /** Recettes contenant un nom d'ingrédient exact. Si l'API ne renvoie rien, le résultat est une liste vide. */
    suspend fun filterByIngredient(ingredientName: String): DataResult<List<MealSummary>> =
        call {
            api.filterByIngredient(ApiConstants.ingredientParameter(ingredientName))
        }.flatMap { response ->
            when (val payload = MealsPayload.from(response)) {
                is MealsPayload.Items -> DataResult.Success(
                    payload.meals
                        .mapNotNull { decodeOrNull<MealSummaryDto>(it)?.toDomain() }
                        .distinctBy { it.id }
                )
                MealsPayload.NoData -> DataResult.Success(emptyList())
                MealsPayload.AccessMessage -> DataResult.Failure(DomainError.SERVICE)
            }
        }

    /** Recette complète. Si l'identifiant n'existe pas, renvoie Success(null) : ce n'est pas une erreur. */
    suspend fun lookupMeal(mealId: String): DataResult<Meal?> =
        call { api.lookupMeal(mealId) }.flatMap { response ->
            when (val payload = MealsPayload.from(response)) {
                is MealsPayload.Items ->
                    DataResult.Success(decodeOrNull<MealDto>(payload.meals.first())?.toDomain())
                MealsPayload.NoData -> DataResult.Success(null)
                MealsPayload.AccessMessage -> DataResult.Failure(DomainError.SERVICE)
            }
        }

    /** Lit un objet JSON dans le type demandé ; null s'il est mal formé, au lieu d'une exception. */
    private inline fun <reified T> decodeOrNull(element: JsonObject): T? =
        runCatching { json.decodeFromJsonElement<T>(element) }.getOrNull()

    /** Appel réseau avec une seule nouvelle tentative pour les erreurs temporaires. */
    private suspend fun call(request: suspend () -> JsonObject): DataResult<JsonObject> =
        try {
            DataResult.Success(request())
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (firstError: Throwable) {
            if (!NetworkErrorMapper.isRetryable(firstError)) {
                failure(firstError)
            } else {
                delay(ApiConstants.RETRY_DELAY_MILLIS)
                try {
                    DataResult.Success(request())
                } catch (cancellation: CancellationException) {
                    throw cancellation
                } catch (secondError: Throwable) {
                    failure(secondError)
                }
            }
        }

    /** Journalise l'échec en débogage et le convertit en erreur du domaine. */
    private fun failure(error: Throwable): DataResult.Failure {
        if (BuildConfig.DEBUG) {
            Log.w(TAG, "TheMealDB call failed: ${error::class.java.simpleName}")
        }
        return DataResult.Failure(NetworkErrorMapper.toDomainError(error))
    }

    /** Enchaîne une seconde étape seulement si la première a réussi. */
    private inline fun <T, R> DataResult<T>.flatMap(transform: (T) -> DataResult<R>): DataResult<R> =
        when (this) {
            is DataResult.Success -> transform(value)
            is DataResult.Failure -> this
        }

    private companion object {
        const val TAG = "MealRemoteDataSource"
    }
}
