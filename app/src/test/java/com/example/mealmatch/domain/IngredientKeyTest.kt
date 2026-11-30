package com.example.mealmatch.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/** Exemples de la phase 6, section 4.7. */
class IngredientKeyTest {

    @Test
    fun `singular and plural give the same key`() {
        assertEquals("chicken breast", IngredientKey.of("Chicken Breast"))
        assertEquals("chicken breast", IngredientKey.of("Chicken Breasts"))
        assertEquals(IngredientKey.of("Egg"), IngredientKey.of("Eggs"))
        assertEquals(IngredientKey.of("Onion"), IngredientKey.of("Onions"))
        assertEquals("tomato", IngredientKey.of("Tomatoes"))
    }

    @Test
    fun `irregular plurals use the table`() {
        assertEquals("bay leaf", IngredientKey.of("Bay Leaves"))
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
        assertEquals("free-range egg beaten", IngredientKey.of("Free-range Egg, Beaten"))
        assertEquals("free-range egg beaten", IngredientKey.of("Free-range Eggs, Beaten"))
    }

    @Test
    fun `accents case and extra spaces are ignored`() {
        assertEquals("gruyere", IngredientKey.of("Gruyère"))
        assertEquals("gruyere", IngredientKey.of("  GRUYERE  "))
        assertEquals("brown rice", IngredientKey.of("brown   rice"))
    }

    @Test
    fun `precisions and synonyms stay different`() {
        assertNotEquals(IngredientKey.of("Garlic"), IngredientKey.of("Minced Garlic"))
        assertNotEquals(IngredientKey.of("Zucchini"), IngredientKey.of("Courgettes"))
    }
}
