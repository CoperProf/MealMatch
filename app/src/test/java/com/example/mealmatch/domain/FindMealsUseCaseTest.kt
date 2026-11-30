package com.example.mealmatch.domain

import com.example.mealmatch.domain.model.DataResult
import com.example.mealmatch.domain.model.DomainError
import com.example.mealmatch.domain.model.IngredientCatalog
import com.example.mealmatch.domain.model.Meal
import com.example.mealmatch.domain.model.MealSummary
import com.example.mealmatch.domain.repository.MealRepository
import com.example.mealmatch.domain.usecase.FindMealsUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Faux dépôt écrit à la main, sans bibliothèque de simulation (phase 4, 3.5). */
private class FakeMealRepository(
    private val filters: Map<String, DataResult<List<MealSummary>>>,
    private val meals: Map<String, DataResult<Meal?>>
) : MealRepository {

    val filterCalls = mutableListOf<String>()

    override suspend fun findMealsByIngredient(ingredientName: String): DataResult<List<MealSummary>> {
        filterCalls += ingredientName
        return filters[ingredientName] ?: DataResult.Success(emptyList())
    }

    override suspend fun getMeal(mealId: String): DataResult<Meal?> =
        meals[mealId] ?: DataResult.Success(null)
}

private fun summary(id: String) = MealSummary(id = id, name = "Meal $id", thumbnailUrl = null)

class FindMealsUseCaseTest {

    private val catalog = IngredientCatalog(listOf("Chicken Breast", "Chicken Breasts", "Rice", "Egg"))

    @Test
    fun `every variant of an ingredient is queried`() = runTest {
        val repository = FakeMealRepository(
            filters = mapOf(
                "Chicken Breast" to DataResult.Success(listOf(summary("1"))),
                "Chicken Breasts" to DataResult.Success(listOf(summary("2")))
            ),
            meals = mapOf(
                "1" to DataResult.Success(testMeal("1", "Chicken Breast", "Rice")),
                "2" to DataResult.Success(testMeal("2", "Chicken Breasts"))
            )
        )
        val result = FindMealsUseCase(repository)(ingredients("Chicken Breast"), catalog)

        assertEquals(setOf("Chicken Breast", "Chicken Breasts"), repository.filterCalls.toSet())
        val value = (result as DataResult.Success).value
        assertEquals(listOf("2", "1"), value.matches.map { it.meal.id })
        assertFalse(value.partial)
    }

    @Test
    fun `all filter calls failing is an error`() = runTest {
        val repository = FakeMealRepository(
            filters = mapOf(
                "Rice" to DataResult.Failure(DomainError.SERVICE),
                "Egg" to DataResult.Failure(DomainError.NO_CONNECTION)
            ),
            meals = emptyMap()
        )
        val result = FindMealsUseCase(repository)(ingredients("Rice", "Egg"), catalog)
        assertEquals(DataResult.Failure(DomainError.NO_CONNECTION), result)
    }

    @Test
    fun `failed details give partial results`() = runTest {
        val repository = FakeMealRepository(
            filters = mapOf("Rice" to DataResult.Success(listOf(summary("1"), summary("2")))),
            meals = mapOf(
                "1" to DataResult.Success(testMeal("1", "Rice")),
                "2" to DataResult.Failure(DomainError.SERVICE)
            )
        )
        val value = (FindMealsUseCase(repository)(ingredients("Rice"), catalog) as DataResult.Success).value
        assertEquals(listOf("1"), value.matches.map { it.meal.id })
        assertTrue(value.partial)
    }

    @Test
    fun `candidates present for more ingredients are kept first`() = runTest {
        val repository = FakeMealRepository(
            filters = mapOf(
                "Rice" to DataResult.Success(listOf(summary("1"), summary("2"))),
                "Egg" to DataResult.Success(listOf(summary("2"), summary("3")))
            ),
            meals = mapOf(
                "1" to DataResult.Success(testMeal("1", "Rice")),
                "2" to DataResult.Success(testMeal("2", "Rice", "Egg")),
                "3" to DataResult.Success(testMeal("3", "Egg"))
            )
        )
        val useCase = FindMealsUseCase(repository, maxCandidates = 2)
        val value = (useCase(ingredients("Rice", "Egg"), catalog) as DataResult.Success).value
        assertEquals(listOf("1", "2"), value.matches.map { it.meal.id }.sorted())
    }

    @Test
    fun `recipes without entered ingredient are hidden`() = runTest {
        val repository = FakeMealRepository(
            filters = mapOf("Egg" to DataResult.Success(listOf(summary("1"), summary("2")))),
            meals = mapOf(
                "1" to DataResult.Success(testMeal("1", "Salt", "Water")),
                "2" to DataResult.Success(testMeal("2", "Egg", "Milk"))
            )
        )
        val value = (FindMealsUseCase(repository)(ingredients("Egg"), catalog) as DataResult.Success).value
        assertEquals(listOf("2"), value.matches.map { it.meal.id })
    }

    @Test
    fun `empty selection does not call the source`() = runTest {
        val repository = FakeMealRepository(emptyMap(), emptyMap())
        val value = (FindMealsUseCase(repository)(emptyList(), catalog) as DataResult.Success).value
        assertTrue(value.matches.isEmpty())
        assertTrue(repository.filterCalls.isEmpty())
    }
}
