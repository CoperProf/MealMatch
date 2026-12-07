package com.example.mealmatch.domain.model

/**
 * Erreurs que la couche data peut renvoyer, réduites à trois cas que l'écran sait expliquer.
 * Les exceptions techniques (réseau, JSON...) sont traduites avant d'arriver ici.
 * Une recette introuvable n'est pas une erreur : elle est renvoyée comme DataResult.Success(null).
 */
enum class DomainError {
    NO_CONNECTION,
    SERVICE,
    UNKNOWN
}

/**
 * Résultat d'une opération qui peut échouer : soit une valeur, soit une erreur du domaine.
 * Évite de faire remonter des exceptions jusqu'aux écrans.
 */
sealed interface DataResult<out T> {
    data class Success<T>(val value: T) : DataResult<T>
    data class Failure(val error: DomainError) : DataResult<Nothing>
}
