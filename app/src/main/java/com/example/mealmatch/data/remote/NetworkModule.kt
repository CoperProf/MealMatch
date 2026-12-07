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

    /**
     * Lecteur JSON tolérant : les champs inconnus sont ignorés et les valeurs absentes ou invalides
     * prennent la valeur par défaut. Une réponse un peu différente ne fait donc pas échouer la lecture.
     */
    val json: Json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        coerceInputValues = true
        isLenient = true
    }

    /**
     * Client HTTP avec des délais d'attente et 4 requêtes simultanées au plus.
     * Les nouvelles tentatives automatiques d'OkHttp sont coupées : MealRemoteDataSource gère la sienne.
     */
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
            // Journal des appels en débogage seulement ; la clé d'API est masquée dans les adresses.
            val logger = HttpLoggingInterceptor { message ->
                Log.d(LOG_TAG, message.replace(ApiConstants.BASE_URL, ApiConstants.LOGGED_BASE_URL))
            }.apply { level = HttpLoggingInterceptor.Level.BASIC }
            builder.addInterceptor(logger)
        }
        return builder.build()
    }

    /** Service Retrofit qui convertit les réponses avec kotlinx.serialization. */
    fun createMealApi(client: OkHttpClient): MealApi =
        Retrofit.Builder()
            .baseUrl(ApiConstants.BASE_URL)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(MealApi::class.java)
}
