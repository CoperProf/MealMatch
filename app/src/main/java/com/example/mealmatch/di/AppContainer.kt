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
 * Conteneur de dépendances écrit à la main (sans bibliothèque d'injection), créé une seule fois par
 * MealMatchApp. Il construit chaque objet au premier usage (by lazy) et garantit une seule instance
 * de la base et de DataStore pour toute l'application.
 */
class AppContainer(context: Context) {

    private val appContext: Context = context.applicationContext

    /** Portée de coroutines qui vit aussi longtemps que l'application, pour les travaux qui doivent survivre aux écrans. */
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

    /** Dépôts exposés aux ViewModels, sous forme d'interfaces du domaine. */
    val mealRepository: MealRepository by lazy {
        MealRepositoryImpl(remoteDataSource, database.favoriteMealDao())
    }

    val favoritesRepository: FavoritesRepository by lazy {
        FavoritesRepositoryImpl(database.favoriteMealDao())
    }

    val settingsRepository: SettingsRepository by lazy {
        SettingsRepositoryImpl(settingsDataStore, applicationScope)
    }

    /** Ingrédients choisis par l'utilisateur, partagés entre les écrans et gardés pendant la session. */
    val selectedIngredients: SelectedIngredients = SelectedIngredients()

    /** Catalogue lu une seule fois depuis le fichier local, au premier besoin. */
    val ingredientCatalog: Deferred<IngredientCatalog> =
        applicationScope.async(start = CoroutineStart.LAZY) { catalogDataSource.load() }

    /** Recherche des recettes et calcul des scores. */
    val findMealsUseCase: FindMealsUseCase by lazy { FindMealsUseCase(mealRepository, favoritesRepository) }
}
