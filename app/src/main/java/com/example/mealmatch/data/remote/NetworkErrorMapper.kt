package com.example.mealmatch.data.remote

import com.example.mealmatch.domain.model.DomainError
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.NoRouteToHostException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException

/** Traduit les exceptions réseau et de lecture en erreurs du domaine, que l'interface sait afficher. */
object NetworkErrorMapper {

    private const val HTTP_TOO_MANY_REQUESTS = 429
    private const val HTTP_SERVER_ERROR_START = 500

    /**
     * Pas de réseau ou serveur injoignable : NO_CONNECTION. Délai dépassé, erreur HTTP ou réponse
     * illisible : SERVICE (le service répond mal). Tout le reste : UNKNOWN.
     */
    fun toDomainError(error: Throwable): DomainError = when (error) {
        is UnknownHostException,
        is ConnectException,
        is NoRouteToHostException -> DomainError.NO_CONNECTION
        is SocketTimeoutException -> DomainError.SERVICE
        is SSLException -> DomainError.SERVICE
        is HttpException -> DomainError.SERVICE
        is SerializationException -> DomainError.SERVICE
        is IllegalArgumentException -> DomainError.SERVICE
        is IOException -> DomainError.NO_CONNECTION
        else -> DomainError.UNKNOWN
    }

    /**
     * Indique si l'erreur peut disparaître en réessayant : coupure réseau, délai dépassé,
     * trop de requêtes (429) ou erreur du serveur (5xx). Une erreur de certificat ne se répare pas seule.
     */
    fun isRetryable(error: Throwable): Boolean = when (error) {
        is SSLException -> false
        is UnknownHostException,
        is ConnectException,
        is NoRouteToHostException,
        is SocketTimeoutException -> true
        is HttpException ->
            error.code() == HTTP_TOO_MANY_REQUESTS || error.code() >= HTTP_SERVER_ERROR_START
        else -> false
    }
}
