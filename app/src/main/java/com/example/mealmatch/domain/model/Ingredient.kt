package com.example.mealmatch.domain.model

import com.example.mealmatch.domain.IngredientKey

/**
 * Un ingrédient, identifié par sa clé de comparaison.
 *
 * Ce n'est pas une data class : l'égalité ne porte que sur la clé, pas sur le nom affiché.
 * Ainsi « Egg » et « Eggs » sont le même ingrédient (même clé « egg »), ce qui sert aux doublons,
 * au score et aux ensembles (Set).
 */
class Ingredient(rawName: String) {

    /** Nom affiché, sans espaces en trop. */
    val name: String = rawName.trim().replace(Regex("\\s+"), " ")

    /** Clé de comparaison, calculée une seule fois. */
    val key: String = IngredientKey.of(name)

    override fun equals(other: Any?): Boolean =
        other is Ingredient && other.key == key

    override fun hashCode(): Int = key.hashCode()

    override fun toString(): String = name
}
