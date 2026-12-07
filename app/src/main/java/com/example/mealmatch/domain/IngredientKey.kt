package com.example.mealmatch.domain

import java.text.Normalizer
import java.util.Locale

/**
 * Calcule la clé de comparaison d'un nom d'ingrédient.
 *
 * TheMealDB écrit le même ingrédient de plusieurs façons (« Egg », « Eggs », « egg »...).
 * La clé gomme ces différences : minuscules, sans accents, sans ponctuation, sans espace
 * et chaque mot au singulier. Exemple : « Chicken Breasts » donne « chickenbreast ».
 * Deux noms qui ont la même clé sont considérés comme le même ingrédient, que le nom vienne
 * de la saisie de l'utilisateur, du catalogue ou d'une recette.
 */
object IngredientKey {

    private val combiningMarks = Regex("\\p{Mn}+")
    private val punctuation = Regex("[^a-z0-9\\s-]")
    private val whitespace = Regex("\\s+")
    private val edgeHyphens = Regex("^-+|-+$")
    private val validFormat = Regex("^[a-z0-9-]+$")

    /** Pluriels qui ne suivent pas les règles générales ci-dessous. */
    private val irregularPlurals = mapOf(
        "leaves" to "leaf",
        "loaves" to "loaf",
        "halves" to "half",
        "knives" to "knife"
    )

    /** Terminaisons en « s » qui ne sont pas des pluriels (« glass », « couscous », « anis »). */
    private val protectedEndings = listOf("ss", "us", "is")

    /** Pluriels en « es » dont il faut retirer les deux lettres (« peaches » donne « peach »). */
    private val esEndings = listOf("ches", "shes", "xes", "zes")

    /**
     * Clé d'un nom. Renvoie un texte vide si le nom ne contient aucune lettre ni aucun chiffre
     * (par exemple « !!! »).
     */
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

    /** Vrai si la clé n'est faite que de minuscules, de chiffres et de tirets : c'est le format attendu. */
    fun isValid(key: String): Boolean = validFormat.matches(key)

    /**
     * Met un mot anglais au singulier avec des règles simples.
     * Les mots courts (3 lettres ou moins) ne sont jamais modifiés, pour ne pas abîmer « gas » ou « pus ».
     */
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
