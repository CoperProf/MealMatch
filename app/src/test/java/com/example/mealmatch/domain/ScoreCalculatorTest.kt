package com.example.mealmatch.domain

import com.example.mealmatch.domain.model.IngredientStatus
import com.example.mealmatch.domain.model.MatchScore
import com.example.mealmatch.domain.model.ResultsFilter
import com.example.mealmatch.domain.model.ScoreLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Calcul du score : ingrédients de base ignorés, doublons fusionnés, arrondi et niveaux. */
class ScoreCalculatorTest {

    @Test
    fun `three of five gives 60 percent`() {
        val match = ScoreCalculator.match(
            testMeal("1", "Lemon", "Sugar", "Mint", "Cream", "Ice"),
            ingredients("Lemon", "Sugar", "Mint")
        )
        assertEquals(3, match.score?.owned)
        assertEquals(5, match.score?.total)
        assertEquals(60, match.score?.percent)
        assertEquals(ScoreLevel.SOME_MISSING, match.score?.level)
    }

    @Test
    fun `staple ingredient is assumed owned`() {
        val match = ScoreCalculator.match(
            testMeal("1", "Lemon", "Sugar", "Mint", "Water", "Ice"),
            ingredients("Lemon", "Sugar", "Mint")
        )
        assertEquals(80, match.score?.percent)
        assertEquals(ScoreLevel.ALMOST_READY, match.score?.level)
        assertEquals(IngredientStatus.ASSUMED, match.lines[3].status)
    }

    @Test
    fun `staple families include variants`() {
        val match = ScoreCalculator.match(
            testMeal("1", "Flour", "Olive Oil", "Sea Salt", "Black Pepper"),
            ingredients("Flour")
        )
        assertEquals(100, match.score?.percent)
    }

    @Test
    fun `duplicate lines count once`() {
        val match = ScoreCalculator.match(
            testMeal("1", "Salt", "Flour", "Salt", "Egg"),
            ingredients("Flour", "Egg")
        )
        assertEquals(3, match.score?.total)
        assertEquals(100, match.score?.percent)
        assertEquals(ScoreLevel.COMPLETE, match.score?.level)
        assertEquals(4, match.lines.size)
    }

    @Test
    fun `plural in the recipe matches the user ingredient`() {
        val match = ScoreCalculator.match(testMeal("1", "Eggs", "Milk"), ingredients("Egg"))
        assertEquals(IngredientStatus.OWNED, match.lines[0].status)
        assertEquals(50, match.score?.percent)
    }

    @Test
    fun `recipe without entered ingredient is hidden`() {
        val match = ScoreCalculator.match(testMeal("1", "Salt", "Oil", "Water"), ingredients("Apple"))
        assertFalse(ScoreCalculator.containsSelectedIngredient(match))
    }

    @Test
    fun `recipe without ingredient has no score`() {
        val match = ScoreCalculator.match(testMeal("1"), ingredients("Apple"))
        assertNull(match.score)
        assertFalse(ScoreCalculator.containsSelectedIngredient(match))
    }

    @Test
    fun `empty user list gives zero owned`() {
        val match = ScoreCalculator.match(testMeal("1", "Lemon", "Sugar"), emptyList())
        assertEquals(0, match.score?.percent)
        assertNull(match.score?.level)
    }

    @Test
    fun `percent is rounded half up`() {
        assertEquals(67, MatchScore(owned = 2, total = 3).percent)
        assertEquals(13, MatchScore(owned = 1, total = 8).percent)
        assertEquals(33, MatchScore(owned = 1, total = 3).percent)
    }

    @Test
    fun `levels follow the displayed percent`() {
        assertEquals(ScoreLevel.COMPLETE, ScoreLevel.fromPercent(100))
        assertEquals(ScoreLevel.ALMOST_READY, ScoreLevel.fromPercent(75))
        assertEquals(ScoreLevel.SOME_MISSING, ScoreLevel.fromPercent(74))
        assertEquals(ScoreLevel.SOME_MISSING, ScoreLevel.fromPercent(40))
        assertEquals(ScoreLevel.MANY_MISSING, ScoreLevel.fromPercent(39))
        assertEquals(ScoreLevel.MANY_MISSING, ScoreLevel.fromPercent(1))
        assertNull(ScoreLevel.fromPercent(0))
    }

    @Test
    fun `equal percent puts more owned ingredients first`() {
        val a = ScoreCalculator.match(testMeal("A", "Egg", "Flour", "Milk", "Sugar", "Butter"),
            ingredients("Egg", "Flour", "Milk", "Sugar", "Butter"))
        val b = ScoreCalculator.match(testMeal("B", "Egg"), ingredients("Egg", "Flour", "Milk", "Sugar", "Butter"))
        val sorted = listOf(b, a).sortedWith(ScoreCalculator.resultOrder)
        assertEquals(listOf("A", "B"), sorted.map { it.meal.id })
    }

    @Test
    fun `sort uses category then name with missing category last`() {
        val selected = ingredients("Egg")
        val noCategory = ScoreCalculator.match(testMeal("1", "Egg", name = "Alpha", category = null), selected)
        val beef = ScoreCalculator.match(testMeal("2", "Egg", name = "Zeta", category = "Beef"), selected)
        val dessertB = ScoreCalculator.match(testMeal("3", "Egg", name = "beta", category = "Dessert"), selected)
        val dessertA = ScoreCalculator.match(testMeal("4", "Egg", name = "Apple pie", category = "Dessert"), selected)
        val sorted = listOf(noCategory, dessertB, beef, dessertA).sortedWith(ScoreCalculator.resultOrder)
        assertEquals(listOf("2", "4", "3", "1"), sorted.map { it.meal.id })
    }

    @Test
    fun `filters use exact category and minimum score`() {
        val selected = ingredients("Egg")
        val full = ScoreCalculator.match(testMeal("1", "Egg", category = "Dessert"), selected)
        val half = ScoreCalculator.match(testMeal("2", "Egg", "Milk", category = "Dessert"), selected)
        val beef = ScoreCalculator.match(testMeal("3", "Egg", category = "Beef"), selected)
        val all = listOf(full, half, beef)

        assertEquals(listOf("1", "2"), ResultsFilter(category = "Dessert").apply(all).map { it.meal.id })
        assertEquals(listOf("1", "3"), ResultsFilter(minScore = 60).apply(all).map { it.meal.id })
        assertEquals(listOf("Beef", "Dessert"), ResultsFilter.categoriesOf(all))
        assertTrue(ResultsFilter(minScore = 40).isActive)
    }
}
