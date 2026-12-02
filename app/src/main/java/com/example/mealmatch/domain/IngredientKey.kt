package com.example.mealmatch.domain

import java.text.Normalizer
import java.util.Locale

/**
 * Clé de correspondance d'un ingrédient (D-107, phase 6 section 4.7, décision B-10).
 * Format vérifié : minuscules, sans accents, sans ponctuation, **sans espace**, chaque mot au singulier.
 * Exemple : « Chicken Breasts » donne « chickenbreast ».
 * Deux noms qui ont la même clé désignent le même ingrédient pour le score.
 * La même fonction sert pour l'utilisateur, le catalogue et les recettes.
 */
object IngredientKey {

    private val combiningMarks = Regex("\\p{Mn}+")
    private val punctuation = Regex("[^a-z0-9\\s-]")
    private val whitespace = Regex("\\s+")
    private val edgeHyphens = Regex("^-+|-+$")
    private val validFormat = Regex("^[a-z0-9-]+$")

    /** Pluriels irréguliers (règle 1). */
    private val irregularPlurals = mapOf(
        "leaves" to "leaf",
        "loaves" to "loaf",
        "halves" to "half",
        "knives" to "knife"
    )

    /** Mots dont la terminaison ne doit pas être touchée (règle 2). */
    private val protectedEndings = listOf("ss", "us", "is")

    private val esEndings = listOf("ches", "shes", "xes", "zes")

    /** Clé d'un nom ; texte vide si le nom ne contient aucune lettre ni aucun chiffre. */
    fun of(name: String): String {
        val lower = name.lowercase(Locale.ROOT)
        val withoutAccents = Normalizer.normalize(lower, Normalizer.Form.NFD)
            .replace(combiningMarks, "")
        return withoutAccents
            .replace(punctuation, " ")
            .split(whitespace)
            .map { word -> word.replace(edgeHyphens, "") }
            .filter { word -> word.isNotEmpty() }
            .joinToString("") { word -> singular(word) }
    }

    /** Vérification du format d'une clé (B-10) : minuscules, chiffres ou tirets, sans espace ni accent. */
    fun isValid(key: String): Boolean = validFormat.matches(key)

    fun singular(word: String): String {
        irregularPlurals[word]?.let { return it }
        return when {
            protectedEndings.any { word.endsWith(it) } -> word
            word.length > 4 && word.endsWith("ies") -> word.dropLast(3) + "y"
            word.endsWith("oes") -> word.dropLast(2)
            esEndings.any { word.endsWith(it) } -> word.dropLast(2)
            word.length > 3 && word.endsWith("s") -> word.dropLast(1)
            else -> word
        }
    }
}
