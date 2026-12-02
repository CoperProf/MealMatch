package com.example.mealmatch.domain.model

import com.example.mealmatch.domain.IngredientKey

/**
 * Un ingrédient en tant que concept (phase 5, section 3.2).
 * Deux Ingredient sont égaux si leurs clés de correspondance sont égales.
 */
class Ingredient(rawName: String) {

    val name: String = rawName.trim().replace(Regex("\\s+"), " ")

    val key: String = IngredientKey.of(name)

    override fun equals(other: Any?): Boolean =
        other is Ingredient && other.key == key

    override fun hashCode(): Int = key.hashCode()

    override fun toString(): String = name
}
