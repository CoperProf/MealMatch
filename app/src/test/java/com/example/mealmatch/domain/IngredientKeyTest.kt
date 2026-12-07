package com.example.mealmatch.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Calcul de la clé de correspondance d'un nom d'ingrédient (casse, accents, espaces, pluriels). */
class IngredientKeyTest {

    @Test
    fun `singular and plural give the same key`() {
        assertEquals("chickenbreast", IngredientKey.of("Chicken Breast"))
        assertEquals("chickenbreast", IngredientKey.of("Chicken Breasts"))
        assertEquals(IngredientKey.of("Egg"), IngredientKey.of("Eggs"))
        assertEquals(IngredientKey.of("Onion"), IngredientKey.of("Onions"))
        assertEquals("tomato", IngredientKey.of("Tomatoes"))
    }

    @Test
    fun `irregular plurals use the table`() {
        assertEquals("bayleaf", IngredientKey.of("Bay Leaves"))
        assertEquals("loaf", IngredientKey.of("Loaves"))
    }

    @Test
    fun `ies and ches endings are singularized`() {
        assertEquals("raspberry", IngredientKey.of("Raspberries"))
        assertEquals("anchovy", IngredientKey.of("Anchovies"))
        assertEquals("radish", IngredientKey.of("Radishes"))
    }

    @Test
    fun `protected endings are left unchanged`() {
        assertEquals("watercress", IngredientKey.of("Watercress"))
        assertEquals("couscous", IngredientKey.of("Couscous"))
        assertEquals("asparagus", IngredientKey.of("Asparagus"))
    }

    @Test
    fun `every word is singularized and punctuation removed`() {
        assertEquals("free-rangeeggbeaten", IngredientKey.of("Free-range Egg, Beaten"))
        assertEquals("free-rangeeggbeaten", IngredientKey.of("Free-range Eggs, Beaten"))
    }

    @Test
    fun `accents case and spaces are ignored`() {
        assertEquals("gruyere", IngredientKey.of("Gruyère"))
        assertEquals("gruyere", IngredientKey.of("  GRUYERE  "))
        assertEquals("brownrice", IngredientKey.of("brown   rice"))
        assertEquals(IngredientKey.of("Olive Oil"), IngredientKey.of("olive oil"))
    }

    @Test
    fun `precisions and synonyms stay different`() {
        assertNotEquals(IngredientKey.of("Garlic"), IngredientKey.of("Minced Garlic"))
        assertNotEquals(IngredientKey.of("Zucchini"), IngredientKey.of("Courgettes"))
    }

    @Test
    fun `key format is lowercase without spaces or accents`() {
        assertTrue(IngredientKey.isValid(IngredientKey.of("Crème Fraîche")))
        assertTrue(IngredientKey.isValid("free-rangeegg"))
        assertFalse(IngredientKey.isValid("chicken breast"))
        assertFalse(IngredientKey.isValid("Chicken"))
        assertFalse(IngredientKey.isValid("crème"))
        assertFalse(IngredientKey.isValid(IngredientKey.of("!!! ???")))
    }
}
