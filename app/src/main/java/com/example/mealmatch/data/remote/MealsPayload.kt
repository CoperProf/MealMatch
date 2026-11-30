package com.example.mealmatch.data.remote

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/** Les formes possibles du champ « meals » (phase 6, 3.5). */
sealed interface MealsPayload {

    /** Liste avec au moins un élément. */
    data class Items(val meals: List<JsonObject>) : MealsPayload

    /** null, liste vide ou texte : aucune donnée (Q-074). */
    data object NoData : MealsPayload

    /** Objet : message de niveau d'accès, traité comme une erreur du service. */
    data object AccessMessage : MealsPayload

    companion object {
        private const val MEALS_FIELD = "meals"

        fun from(response: JsonObject): MealsPayload =
            when (val meals: JsonElement? = response[MEALS_FIELD]) {
                null, JsonNull -> NoData
                is JsonArray -> {
                    val items = meals.filterIsInstance<JsonObject>()
                    if (items.isEmpty()) NoData else Items(items)
                }
                is JsonPrimitive -> NoData
                is JsonObject -> AccessMessage
            }
    }
}
