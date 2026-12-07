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
 *
 * @property matches recettes triées, avec leur score
 * @property partial vrai si une partie des appels a échoué : la liste peut être incomplète
 * @property offline vrai si la connexion manquait et que la recherche s'est faite dans les favoris
 */
data class MealSearchResult(
    val matches: List<MealMatch>,
    val partial: Boolean,
    val offline: Boolean = false
)

/**
 * Recherche les recettes réalisables avec les ingrédients de l'utilisateur.
 *
 * TheMealDB ne sait filtrer que par un seul ingrédient à la fois (le filtre multiple est payant).
 * La recherche se fait donc en plusieurs étapes :
 * 1. un appel de filtre pour chaque écriture de chaque ingrédient ;
 * 2. fusion des réponses, en comptant pour chaque recette combien d'ingrédients saisis elle contient ;
 * 3. sélection des recettes les plus prometteuses (25 au plus, pour limiter les appels) ;
 * 4. chargement du détail de chacune ;
 * 5. calcul du score, retrait des recettes sans ingrédient saisi, puis tri.
 *
 * Sans connexion, la recherche se fait dans les favoris enregistrés sur l'appareil.
 */
class FindMealsUseCase(
    private val mealRepository: MealRepository,
    private val favoritesRepository: FavoritesRepository,
    private val maxCandidates: Int = MAX_CANDIDATES,
    private val maxParallelRequests: Int = MAX_PARALLEL_REQUESTS
) {

    /** Lance la recherche. Les appels se font en parallèle, 4 au plus en même temps. */
    suspend operator fun invoke(
        selected: List<Ingredient>,
        catalog: IngredientCatalog
    ): DataResult<MealSearchResult> = coroutineScope {
        // Sans ingrédient, il n'y a rien à chercher : on évite tout appel réseau.
        if (selected.isEmpty()) return@coroutineScope DataResult.Success(MealSearchResult(emptyList(), false))

        val semaphore = Semaphore(maxParallelRequests)

        // Étape 1 : un appel de filtre par écriture de chaque ingrédient.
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

        // Étape 3 : les recettes qui contiennent le plus d'ingrédients saisis ; à égalité, l'ordre de l'API est gardé.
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

    /** Étape 5 : score de chaque recette, retrait de celles sans ingrédient saisi, puis tri. */
    private fun scoreAndSort(meals: List<Meal>, selected: List<Ingredient>): List<MealMatch> =
        meals
            .map { ScoreCalculator.match(it, selected) }
            .filter { ScoreCalculator.containsSelectedIngredient(it) }
            .sortedWith(ScoreCalculator.resultOrder)

    /**
     * Appelée quand tous les appels ont échoué. Sans connexion, la recherche se fait dans les favoris :
     * seuls ceux qui contiennent un ingrédient saisi sont gardés. Pour toute autre erreur,
     * l'erreur est renvoyée à l'écran.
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

    /** Choisit l'erreur à montrer quand plusieurs appels ont échoué : l'absence de connexion passe en premier. */
    private fun mostRelevant(errors: List<DomainError>): DomainError = when {
        DomainError.NO_CONNECTION in errors -> DomainError.NO_CONNECTION
        DomainError.SERVICE in errors -> DomainError.SERVICE
        else -> DomainError.UNKNOWN
    }

    companion object {
        /** Nombre maximal de recettes dont on charge le détail : au-delà, la recherche devient trop lente. */
        const val MAX_CANDIDATES = 25

        /** Nombre maximal d'appels simultanés, pour ne pas surcharger l'API gratuite. */
        const val MAX_PARALLEL_REQUESTS = 4
    }
}
