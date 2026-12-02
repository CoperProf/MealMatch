package com.example.mealmatch.domain.model

/**
 * Les trois erreurs simples du domaine (phase 4, 4.3) : aucun détail technique ne remonte à l'écran.
 * Une recette introuvable n'est pas une erreur : c'est un succès sans valeur (DataResult.Success(null)).
 */
enum class DomainError {
    NO_CONNECTION,
    SERVICE,
    UNKNOWN
}

/** Résultat d'une opération qui peut échouer. */
sealed interface DataResult<out T> {
    data class Success<T>(val value: T) : DataResult<T>
    data class Failure(val error: DomainError) : DataResult<Nothing>
}
