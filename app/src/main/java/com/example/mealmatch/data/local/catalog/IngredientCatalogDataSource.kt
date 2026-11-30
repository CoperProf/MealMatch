package com.example.mealmatch.data.local.catalog

import android.content.Context
import android.util.Log
import com.example.mealmatch.BuildConfig
import com.example.mealmatch.data.remote.dto.IngredientListDto
import com.example.mealmatch.domain.model.IngredientCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/**
 * Lit le catalogue d'ingrédients fourni avec l'application (D-099), produit une fois par l'équipe
 * à partir de list.php?i=list. Fonctionne sans connexion ; aucun appel réseau pour la saisie.
 */
class IngredientCatalogDataSource(
    private val context: Context,
    private val json: Json
) {

    suspend fun load(): IngredientCatalog = withContext(Dispatchers.IO) {
        try {
            val text = context.applicationContext.assets.open(FILE_NAME)
                .bufferedReader()
                .use { it.readText() }
            val names = json.decodeFromString<IngredientListDto>(text).meals
                .orEmpty()
                .mapNotNull { it.strIngredient }
            IngredientCatalog(names)
        } catch (error: Exception) {
            if (BuildConfig.DEBUG) Log.e(TAG, "Ingredient catalog could not be read", error)
            IngredientCatalog.EMPTY
        }
    }

    companion object {
        private const val TAG = "IngredientCatalog"
        const val FILE_NAME = "ingredient_catalog.json"
    }
}
