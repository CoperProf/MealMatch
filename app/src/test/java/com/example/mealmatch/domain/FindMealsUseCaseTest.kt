package com.example.mealmatch.domain

import com.example.mealmatch.domain.model.DataResult
import com.example.mealmatch.domain.model.DomainError
import com.example.mealmatch.domain.model.FavoriteMeal
import com.example.mealmatch.domain.model.IngredientCatalog
import com.example.mealmatch.domain.model.Meal
import com.example.mealmatch.domain.model.MealSummary
import com.example.mealmatch.domain.repository.FavoritesRepository
import com.example.mealmatch.domain.repository.MealRepository
import com.example.mealmatch.domain.usecase.FindMealsUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Faux dépôts écrits à la main, sans bibliothèque de simulation : les réponses sont fixées par chaque test. */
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

private class FakeFavoritesRepository(
    private val favorites: List<Meal> = emptyList()
) : FavoritesRepository {

    override fun observeFavorites(): Flow<List<FavoriteMeal>> =
        flowOf(favorites.mapIndexed { index, meal -> FavoriteMeal(meal, savedAt = index.toLong()) })

    override fun observeFavoriteIds(): Flow<Set<String>> = flowOf(favorites.map { it.id }.toSet())

    override suspend fun getFavorite(mealId: String): FavoriteMeal? = null

    override suspend fun add(meal: Meal, savedAt: Long): Boolean = true

    override suspend fun remove(mealId: String): Boolean = true
}

/** Aperçu de recette minimal pour les tests. */
private fun summary(id: String) = MealSummary(id = id, name = "Meal $id", thumbnailUrl = null)

class FindMealsUseCaseTest {

    private val catalog = IngredientCatalog(listOf("Chicken Breast", "Chicken Breasts", "Rice", "Egg"))

    private fun useCase(
        repository: MealRepository,
        favorites: FavoritesRepository = FakeFavoritesRepository(),
        maxCandidates: Int = FindMealsUseCase.MAX_CANDIDATES
    ) = FindMealsUseCase(repository, favorites, maxCandidates)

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
        val result = useCase(repository)(ingredients("Chicken Breast"), catalog)

        assertEquals(setOf("Chicken Breast", "Chicken Breasts"), repository.filterCalls.toSet())
        val value = (result as DataResult.Success).value
        assertEquals(listOf("2", "1"), value.matches.map { it.meal.id })
        assertFalse(value.partial)
        assertFalse(value.offline)
    }

    @Test
    fun `service failure on every call is an error`() = runTest {
        val repository = FakeMealRepository(
            filters = mapOf(
                "Rice" to DataResult.Failure(DomainError.SERVICE),
                "Egg" to DataResult.Failure(DomainError.SERVICE)
            ),
            meals = emptyMap()
        )
        val result = useCase(repository)(ingredients("Rice", "Egg"), catalog)
        assertEquals(DataResult.Failure(DomainError.SERVICE), result)
    }

    @Test
    fun `without connection the search uses the favorites`() = runTest {
        val repository = FakeMealRepository(
            filters = mapOf(
                "Rice" to DataResult.Failure(DomainError.NO_CONNECTION),
                "Egg" to DataResult.Failure(DomainError.SERVICE)
            ),
            meals = emptyMap()
        )
        val favorites = FakeFavoritesRepository(
            listOf(
                testMeal("10", "Rice", "Milk"),
                testMeal("11", "Beef"),
                testMeal("12", "Egg")
            )
        )
        val result = useCase(repository, favorites)(ingredients("Rice", "Egg"), catalog)

        val value = (result as DataResult.Success).value
        assertTrue(value.offline)
        assertEquals(listOf("12", "10"), value.matches.map { it.meal.id })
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
        val value = (useCase(repository)(ingredients("Rice"), catalog) as DataResult.Success).value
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
        val value = (useCase(repository, maxCandidates = 2)(ingredients("Rice", "Egg"), catalog)
            as DataResult.Success).value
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
        val value = (useCase(repository)(ingredients("Egg"), catalog) as DataResult.Success).value
        assertEquals(listOf("2"), value.matches.map { it.meal.id })
    }

    @Test
    fun `empty selection does not call the source`() = runTest {
        val repository = FakeMealRepository(emptyMap(), emptyMap())
        val value = (useCase(repository)(emptyList(), catalog) as DataResult.Success).value
        assertTrue(value.matches.isEmpty())
        assertTrue(repository.filterCalls.isEmpty())
    }
}
