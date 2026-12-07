package com.example.mealmatch.ui

import com.example.mealmatch.domain.model.DataResult
import com.example.mealmatch.domain.model.DomainError
import com.example.mealmatch.domain.model.FavoriteMeal
import com.example.mealmatch.domain.model.Meal
import com.example.mealmatch.domain.model.MealSummary
import com.example.mealmatch.domain.model.ThemeMode
import com.example.mealmatch.domain.model.UserSettings
import com.example.mealmatch.domain.repository.FavoritesRepository
import com.example.mealmatch.domain.repository.MealRepository
import com.example.mealmatch.domain.repository.SettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/** Remplace le fil principal d'Android, absent des tests locaux. */
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule : TestWatcher() {
    override fun starting(description: Description) = Dispatchers.setMain(UnconfinedTestDispatcher())
    override fun finished(description: Description) = Dispatchers.resetMain()
}

/** Toutes les recettes données contiennent l'ingrédient cherché ; error simule une panne complète. */
class FakeMeals(
    var meals: List<Meal> = emptyList(),
    var error: DomainError? = null,
    private val delayMillis: Long = 0
) : MealRepository {

    var filterCalls = 0
        private set

    override suspend fun findMealsByIngredient(ingredientName: String): DataResult<List<MealSummary>> {
        filterCalls++
        delay(delayMillis)
        return error?.let { DataResult.Failure(it) }
            ?: DataResult.Success(meals.map { MealSummary(it.id, it.name, it.thumbnailUrl) })
    }

    override suspend fun getMeal(mealId: String): DataResult<Meal?> =
        error?.let { DataResult.Failure(it) } ?: DataResult.Success(meals.find { it.id == mealId })
}

/** Favoris en mémoire, avec un vrai flux ; writesFail simule une base en panne. */
class FakeFavorites(
    initial: List<FavoriteMeal> = emptyList(),
    var writesFail: Boolean = false
) : FavoritesRepository {

    val stored = MutableStateFlow(initial)

    override fun observeFavorites(): Flow<List<FavoriteMeal>> = stored

    override fun observeFavoriteIds(): Flow<Set<String>> = stored.map { list -> list.map { it.meal.id }.toSet() }

    override suspend fun getFavorite(mealId: String): FavoriteMeal? = stored.value.find { it.meal.id == mealId }

    override suspend fun add(meal: Meal, savedAt: Long): Boolean {
        if (writesFail) return false
        stored.update { it + FavoriteMeal(meal, savedAt) }
        return true
    }

    override suspend fun remove(mealId: String): Boolean {
        if (writesFail) return false
        stored.update { list -> list.filterNot { it.meal.id == mealId } }
        return true
    }
}

/** Préférences en mémoire, avec un vrai flux. */
class FakeSettings : SettingsRepository {
    override val settings = MutableStateFlow(UserSettings())

    override fun setThemeMode(mode: ThemeMode) {
        settings.value = UserSettings(mode)
    }
}
