package com.example.mealmatch.domain.usecase

import com.example.mealmatch.domain.ScoreCalculator
import com.example.mealmatch.domain.model.DataResult
import com.example.mealmatch.domain.model.DomainError
import com.example.mealmatch.domain.model.Ingredient
import com.example.mealmatch.domain.model.IngredientCatalog
import com.example.mealmatch.domain.model.Meal
import com.example.mealmatch.domain.model.MealMatch
import com.example.mealmatch.domain.model.MealSummary
import com.example.mealmatch.domain.repository.FavoritesRepository
import com.example.mealmatch.domain.repository.MealRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

/**
 * Résultat d'une recherche.
 * partial : une partie des appels a échoué (phase 6, 7.3).
 * offline : pas de connexion, résultats cherchés dans les favoris enregistrés (décision B-09).
 */
data class MealSearchResult(
    val matches: List<MealMatch>,
    val partial: Boolean,
    val offline: Boolean = false
)

/**
 * Le seul cas d'usage du domaine : la recherche de recettes (D-096, phase 4 section 4.2).
 * 1. un appel de filtre par variante de chaque ingrédient (le filtre multi-ingrédients est payant) ;
 * 2. fusion et comptage des présences (une fois par ingrédient) ;
 * 3. les K meilleures candidates ;
 * 4. le détail de chaque candidate ;
 * 5. score, masquage des recettes sans ingrédient saisi, tri RM-12.
 * Sans connexion, la recherche se fait dans les favoris enregistrés (B-09).
 */
class FindMealsUseCase(
    private val mealRepository: MealRepository,
    private val favoritesRepository: FavoritesRepository,
    private val maxCandidates: Int = MAX_CANDIDATES,
    private val maxParallelRequests: Int = MAX_PARALLEL_REQUESTS
) {

    suspend operator fun invoke(
        selected: List<Ingredient>,
        catalog: IngredientCatalog
    ): DataResult<MealSearchResult> = coroutineScope {
        // RM-15 : la recherche n'a de sens qu'avec au moins un ingrédient.
        if (selected.isEmpty()) return@coroutineScope DataResult.Success(MealSearchResult(emptyList(), false))

        val semaphore = Semaphore(maxParallelRequests)

        // Étape 1 : un appel de filtre par variante (phase 6, 4.8).
        val filterCalls = selected.flatMap { ingredient ->
            catalog.variantsOf(ingredient).map { variant -> ingredient to variant }
        }
        val filterResults = filterCalls.map { (ingredient, variant) ->
            async {
                ingredient to semaphore.withPermit { mealRepository.findMealsByIngredient(variant) }
            }
        }.awaitAll()

        val filterFailures = filterResults.mapNotNull { (it.second as? DataResult.Failure)?.error }
        if (filterFailures.size == filterResults.size) {
            return@coroutineScope failureOrOffline(filterFailures, selected)
        }

        // Étape 2 : fusion ; une recette compte une seule fois par ingrédient, même via plusieurs variantes.
        val firstSeenOrder = LinkedHashMap<String, MealSummary>()
        val ingredientsByMeal = HashMap<String, MutableSet<String>>()
        filterResults.forEach { (ingredient, result) ->
            if (result is DataResult.Success) {
                result.value.forEach { summary ->
                    firstSeenOrder.putIfAbsent(summary.id, summary)
                    ingredientsByMeal.getOrPut(summary.id) { mutableSetOf() }.add(ingredient.key)
                }
            }
        }

        // Étape 3 : les K candidates ayant le plus de présences ; égalité : ordre de la source (stable).
        val candidates = firstSeenOrder.keys
            .sortedByDescending { ingredientsByMeal[it]?.size ?: 0 }
            .take(maxCandidates)
        if (candidates.isEmpty()) {
            return@coroutineScope DataResult.Success(MealSearchResult(emptyList(), filterFailures.isNotEmpty()))
        }

        // Étape 4 : le détail de chaque candidate, en parallèle borné.
        val detailResults = candidates.map { mealId ->
            async { semaphore.withPermit { mealRepository.getMeal(mealId) } }
        }.awaitAll()

        val detailFailures = detailResults.mapNotNull { (it as? DataResult.Failure)?.error }
        if (detailFailures.size == detailResults.size) {
            return@coroutineScope failureOrOffline(detailFailures, selected)
        }
        val meals: List<Meal> = detailResults.mapNotNull { (it as? DataResult.Success)?.value }

        DataResult.Success(
            MealSearchResult(
                matches = scoreAndSort(meals, selected),
                partial = filterFailures.isNotEmpty() || detailFailures.isNotEmpty()
            )
        )
    }

    /** Étape 5 : score, masquage (RM-11), tri (RM-12). */
    private fun scoreAndSort(meals: List<Meal>, selected: List<Ingredient>): List<MealMatch> =
        meals
            .map { ScoreCalculator.match(it, selected) }
            .filter { ScoreCalculator.containsSelectedIngredient(it) }
            .sortedWith(ScoreCalculator.resultOrder)

    /**
     * Échec complet : sans connexion, recherche dans les favoris enregistrés (B-09) ;
     * pour toute autre erreur, l'erreur est renvoyée telle quelle.
     */
    private suspend fun failureOrOffline(
        errors: List<DomainError>,
        selected: List<Ingredient>
    ): DataResult<MealSearchResult> {
        val error = mostRelevant(errors)
        if (error != DomainError.NO_CONNECTION) return DataResult.Failure(error)
        val favorites = favoritesRepository.observeFavorites().first().map { it.meal }
        return DataResult.Success(
            MealSearchResult(matches = scoreAndSort(favorites, selected), partial = false, offline = true)
        )
    }

    /** L'absence de connexion est l'information la plus utile pour l'utilisateur. */
    private fun mostRelevant(errors: List<DomainError>): DomainError = when {
        DomainError.NO_CONNECTION in errors -> DomainError.NO_CONNECTION
        DomainError.SERVICE in errors -> DomainError.SERVICE
        else -> DomainError.UNKNOWN
    }

    companion object {
        /** K = 25 candidates (D-098, Q-050). */
        const val MAX_CANDIDATES = 25

        /** Requêtes simultanées au plus (phase 6, 2.6). */
        const val MAX_PARALLEL_REQUESTS = 4
    }
}
