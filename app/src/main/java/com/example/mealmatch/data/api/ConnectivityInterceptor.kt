package com.example.mealmatch.data.api

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import okhttp3.CacheControl
import okhttp3.Interceptor
import okhttp3.Response
import java.io.IOException
import java.util.concurrent.TimeUnit

class NoConnectivityException : IOException("Aucune connexion internet")

class ConnectivityInterceptor(context: Context) : Interceptor {

    private val connectivityManager =
        context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    override fun intercept(chain: Interceptor.Chain): Response {
        if (isOnline()) {
            return chain.proceed(chain.request())
        }

        val offlineRequest = chain.request()
            .newBuilder()
            .cacheControl(
                CacheControl.Builder()
                    .onlyIfCached()
                    .maxStale(ApiConstants.OFFLINE_CACHE_MAX_STALE_DAYS, TimeUnit.DAYS)
                    .build()
            )
            .build()

        val cachedResponse = chain.proceed(offlineRequest)
        if (cachedResponse.code == HTTP_GATEWAY_TIMEOUT) {
            cachedResponse.close()
            throw NoConnectivityException()
        }
        return cachedResponse
    }

    private fun isOnline(): Boolean {
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    private companion object {
        const val HTTP_GATEWAY_TIMEOUT = 504
    }
}
