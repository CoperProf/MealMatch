package com.example.mealmatch.data.api

import android.content.Context
import com.example.mealmatch.BuildConfig
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import okhttp3.Cache
import okhttp3.CacheControl
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.File
import java.util.concurrent.TimeUnit

object NetworkModule {

    fun provideGson(): Gson =
        GsonBuilder().create()

    fun provideOkHttpClient(context: Context): OkHttpClient {
        val cache = Cache(
            directory = File(context.applicationContext.cacheDir, ApiConstants.HTTP_CACHE_DIRECTORY),
            maxSize = ApiConstants.HTTP_CACHE_SIZE_BYTES
        )

        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

        val onlineCacheInterceptor = Interceptor { chain ->
            val response = chain.proceed(chain.request())
            response.newBuilder()
                .removeHeader("Pragma")
                .header(
                    "Cache-Control",
                    CacheControl.Builder()
                        .maxAge(ApiConstants.ONLINE_CACHE_MAX_AGE_SECONDS, TimeUnit.SECONDS)
                        .build()
                        .toString()
                )
                .build()
        }

        return OkHttpClient.Builder()
            .cache(cache)
            .addInterceptor(ConnectivityInterceptor(context))
            .addInterceptor(loggingInterceptor)
            .addNetworkInterceptor(onlineCacheInterceptor)
            .connectTimeout(ApiConstants.CONNECT_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(ApiConstants.READ_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(ApiConstants.WRITE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }

    fun provideRetrofit(okHttpClient: OkHttpClient, gson: Gson): Retrofit =
        Retrofit.Builder()
            .baseUrl(ApiConstants.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()

    fun provideMealDbApiService(retrofit: Retrofit): MealDbApiService =
        retrofit.create(MealDbApiService::class.java)

    fun createMealDbApiService(context: Context): MealDbApiService =
        provideMealDbApiService(
            provideRetrofit(
                okHttpClient = provideOkHttpClient(context),
                gson = provideGson()
            )
        )
}
