package com.example.mealmatch.domain

import com.example.mealmatch.domain.model.IngredientCatalog
import com.example.mealmatch.domain.model.IngredientShortcuts
import com.example.mealmatch.domain.model.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Ajout et retrait d'ingrédients (doublons, inconnus, limite) et catalogue regroupé par clé. */
class SelectedIngredientsTest {

    private val catalog = IngredientCatalog(listOf("Eggs", "Egg", "Flour", "Chicken Breast", "Chicken Breasts"))

    @Test
    fun `catalog groups variants under one ingredient`() {
        assertEquals(3, catalog.size)
        val group = catalog.find("chicken breasts")
        assertEquals("Chicken Breast", group?.ingredient?.name)
        assertEquals(listOf("Chicken Breast", "Chicken Breasts"), group?.variants)
    }

    @Test
    fun `known ingredient is added with its catalog name`() {
        val selected = SelectedIngredients()
        val result = selected.add("eggs", catalog)
        assertTrue(result is AddIngredientResult.Added)
        assertEquals(listOf("Egg"), selected.items.value.map { it.name })
    }

    @Test
    fun `duplicate by key is refused`() {
        val selected = SelectedIngredients()
        selected.add("Egg", catalog)
        assertEquals(AddIngredientResult.Duplicate, selected.add("EGGS", catalog))
        assertEquals(1, selected.items.value.size)
    }

    @Test
    fun `unknown and blank inputs are refused`() {
        val selected = SelectedIngredients()
        assertEquals(AddIngredientResult.Unknown, selected.add("Dragon fruit", catalog))
        assertEquals(AddIngredientResult.Blank, selected.add("   ", catalog))
        assertTrue(selected.items.value.isEmpty())
    }

    @Test
    fun `twenty ingredients at most`() {
        val bigCatalog = IngredientCatalog((1..21).map { "Item$it" })
        val selected = SelectedIngredients()
        (1..20).forEach { selected.add("Item$it", bigCatalog) }
        assertEquals(AddIngredientResult.LimitReached, selected.add("Item21", bigCatalog))
        assertEquals(SelectedIngredients.MAX_INGREDIENTS, selected.items.value.size)
    }

    @Test
    fun `remove and clear empty the list`() {
        val selected = SelectedIngredients()
        selected.add("Egg", catalog)
        selected.add("Flour", catalog)
        selected.remove(selected.items.value.first())
        assertEquals(listOf("Flour"), selected.items.value.map { it.name })
        selected.clear()
        assertTrue(selected.items.value.isEmpty())
    }

    @Test
    fun `input without letters has an invalid format`() {
        val selected = SelectedIngredients()
        assertEquals(AddIngredientResult.InvalidFormat, selected.add("!!! ???", catalog))
        assertTrue(selected.items.value.isEmpty())
    }

    @Test
    fun `shortcuts keep only names known by the catalog`() {
        val shortcutCatalog = IngredientCatalog(listOf("Chicken", "Eggs", "Olive Oil", "Dragon Fruit"))
        val names = IngredientShortcuts.availableIn(shortcutCatalog).map { it.name }
        assertEquals(listOf("Chicken", "Eggs", "Olive Oil"), names)
    }

    @Test
    fun `stored theme value falls back to light`() {
        assertEquals(ThemeMode.LIGHT, ThemeMode.fromStorage(null))
        assertEquals(ThemeMode.LIGHT, ThemeMode.fromStorage("BLUE"))
        assertEquals(ThemeMode.LIGHT, ThemeMode.fromStorage("SYSTEM"))
        assertEquals(ThemeMode.DARK, ThemeMode.fromStorage("DARK"))
    }
}
