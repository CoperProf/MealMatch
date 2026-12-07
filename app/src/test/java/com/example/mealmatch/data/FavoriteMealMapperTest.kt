package com.example.mealmatch.data

import com.example.mealmatch.data.local.mapper.toDomain
import com.example.mealmatch.data.local.mapper.toEntity
import com.example.mealmatch.domain.model.FavoriteMeal
import com.example.mealmatch.domain.model.Ingredient
import com.example.mealmatch.domain.model.Meal
import com.example.mealmatch.domain.model.MealIngredient
import org.junit.Assert.assertEquals
import org.junit.Test

/** Conversion des favoris entre domaine et base : aller-retour sans perte et tri des ingrédients par position. */
class FavoriteMealMapperTest {

    private fun meal(lines: List<MealIngredient>, category: String? = "Chicken") = Meal(
        id = "52772",
        name = "Teriyaki Chicken Casserole",
        category = category,
        origin = "Japan",
        instructions = "Preheat oven.\nBake.",
        thumbnailUrl = "https://www.themealdb.com/images/media/meals/example.jpg",
        ingredients = lines
    )

    @Test
    fun `round trip keeps the same meal`() {
        val lines = listOf(
            MealIngredient(Ingredient("Soy Sauce"), "3/4 cup"),
            MealIngredient(Ingredient("Salt"), ""),
            MealIngredient(Ingredient("Salt"), "1 pinch")
        )
        val favorite = FavoriteMeal(meal(lines), savedAt = 1_700_000_000_000L)
        assertEquals(favorite, favorite.toEntity().toDomain())
        assertEquals(listOf("Soy Sauce", "Salt", "Salt"), favorite.toEntity().toDomain().meal.ingredients.map { it.ingredient.name })
    }

    @Test
    fun `round trip with no line and missing category`() {
        val favorite = FavoriteMeal(meal(emptyList(), category = null), savedAt = 1L)
        assertEquals(favorite, favorite.toEntity().toDomain())
    }

    @Test
    fun `round trip with twenty lines`() {
        val lines = (1..20).map { MealIngredient(Ingredient("Item $it"), "$it g") }
        val favorite = FavoriteMeal(meal(lines), savedAt = 2L)
        val back = favorite.toEntity().toDomain()
        assertEquals(favorite, back)
        assertEquals((0..19).toList(), favorite.toEntity().ingredients.map { it.position })
    }

    @Test
    fun `lines are sorted by position when read`() {
        val lines = (1..5).map { MealIngredient(Ingredient("Item $it"), "") }
        val entity = FavoriteMeal(meal(lines), savedAt = 3L).toEntity()
        val shuffled = entity.copy(ingredients = entity.ingredients.reversed())
        assertEquals(
            listOf("Item 1", "Item 2", "Item 3", "Item 4", "Item 5"),
            shuffled.toDomain().meal.ingredients.map { it.ingredient.name }
        )
    }
}
