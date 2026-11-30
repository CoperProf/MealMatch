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

/** Traduit une défaillance technique en erreur du domaine (phase 6, 7.1). */
object NetworkErrorMapper {

    private const val HTTP_TOO_MANY_REQUESTS = 429
    private const val HTTP_SERVER_ERROR_START = 500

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

    /** Une seule nouvelle tentative, uniquement pour les erreurs temporaires (phase 6, 7.2). */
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
