package com.example.mealmatch.data.remote

import android.util.Log
import com.example.mealmatch.BuildConfig
import kotlinx.serialization.json.Json
import okhttp3.Dispatcher
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

/** Construction du client réseau, appelée une seule fois par le conteneur d'assemblage. */
object NetworkModule {

    private const val LOG_TAG = "TheMealDB"

    /** Lecture tolérante : champs inconnus ignorés, tout facultatif (phase 6, 3.1). */
    val json: Json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        coerceInputValues = true
        isLenient = true
    }

    fun createOkHttpClient(): OkHttpClient {
        val dispatcher = Dispatcher().apply {
            maxRequestsPerHost = ApiConstants.MAX_PARALLEL_REQUESTS
        }
        val builder = OkHttpClient.Builder()
            .dispatcher(dispatcher)
            .connectTimeout(ApiConstants.CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(ApiConstants.READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .retryOnConnectionFailure(false)

        if (BuildConfig.DEBUG) {
            // Journal de développement seulement, adresse écrite sans la clé (phase 6, 7.4).
            val logger = HttpLoggingInterceptor { message ->
                Log.d(LOG_TAG, message.replace(ApiConstants.BASE_URL, ApiConstants.LOGGED_BASE_URL))
            }.apply { level = HttpLoggingInterceptor.Level.BASIC }
            builder.addInterceptor(logger)
        }
        return builder.build()
    }

    fun createMealApi(client: OkHttpClient): MealApi =
        Retrofit.Builder()
            .baseUrl(ApiConstants.BASE_URL)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(MealApi::class.java)
}
