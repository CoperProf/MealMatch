package com.example.mealmatch.di

import android.content.Context
import com.example.mealmatch.BuildConfig
import com.example.mealmatch.data.local.catalog.IngredientCatalogDataSource
import com.example.mealmatch.data.local.database.MealMatchDatabase
import com.example.mealmatch.data.local.datastore.SettingsDataStore
import com.example.mealmatch.data.remote.MealRemoteDataSource
import com.example.mealmatch.data.remote.NetworkModule
import com.example.mealmatch.data.repository.FavoritesRepositoryImpl
import com.example.mealmatch.data.repository.MealRepositoryImpl
import com.example.mealmatch.data.repository.SettingsRepositoryImpl
import com.example.mealmatch.domain.SelectedIngredients
import com.example.mealmatch.domain.model.IngredientCatalog
import com.example.mealmatch.domain.repository.FavoritesRepository
import com.example.mealmatch.domain.repository.MealRepository
import com.example.mealmatch.domain.repository.SettingsRepository
import com.example.mealmatch.domain.usecase.FindMealsUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async

/**
 * Assemblage à la main de toutes les dépendances (D-102), créé une seule fois à l'ouverture.
 * Une seule instance de la base et de DataStore pour toute l'application (R-53).
 */
class AppContainer(context: Context) {

    private val appContext: Context = context.applicationContext

    /** Portée liée à la vie de l'application, jamais à celle d'un écran (R-47). */
    val applicationScope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val remoteDataSource: MealRemoteDataSource by lazy {
        MealRemoteDataSource(
            api = NetworkModule.createMealApi(NetworkModule.createOkHttpClient()),
            json = NetworkModule.json
        )
    }

    private val database: MealMatchDatabase by lazy {
        MealMatchDatabase.create(appContext, allowDestructiveMigration = BuildConfig.DEBUG)
    }

    private val settingsDataStore: SettingsDataStore by lazy {
        SettingsDataStore.create(appContext, CoroutineScope(SupervisorJob() + Dispatchers.IO))
    }

    private val catalogDataSource: IngredientCatalogDataSource by lazy {
        IngredientCatalogDataSource(appContext, NetworkModule.json)
    }

    val mealRepository: MealRepository by lazy {
        MealRepositoryImpl(remoteDataSource, database.favoriteMealDao())
    }

    val favoritesRepository: FavoritesRepository by lazy {
        FavoritesRepositoryImpl(database.favoriteMealDao())
    }

    val settingsRepository: SettingsRepository by lazy {
        SettingsRepositoryImpl(settingsDataStore, applicationScope)
    }

    /** Liste d'ingrédients de la session (D-100). */
    val selectedIngredients: SelectedIngredients = SelectedIngredients()

    /** Catalogue lu une seule fois depuis le fichier local, au premier besoin. */
    val ingredientCatalog: Deferred<IngredientCatalog> =
        applicationScope.async(start = CoroutineStart.LAZY) { catalogDataSource.load() }

    val findMealsUseCase: FindMealsUseCase by lazy { FindMealsUseCase(mealRepository, favoritesRepository) }
}
