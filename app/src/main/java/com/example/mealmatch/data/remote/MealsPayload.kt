package com.example.mealmatch.data.remote

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/**
 * Interprétation du champ « meals » des réponses de TheMealDB, qui peut prendre plusieurs formes :
 * une liste de recettes, null, un texte ou un objet selon la requête et le niveau d'accès.
 */
sealed interface MealsPayload {

    /** Liste avec au moins un élément. */
    data class Items(val meals: List<JsonObject>) : MealsPayload

    /** null, liste vide ou texte : aucune recette trouvée. */
    data object NoData : MealsPayload

    /** Objet : message de niveau d'accès, traité comme une erreur du service. */
    data object AccessMessage : MealsPayload

    companion object {
        private const val MEALS_FIELD = "meals"

        /** Classe la réponse dans l'une des trois formes ci-dessus. */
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
