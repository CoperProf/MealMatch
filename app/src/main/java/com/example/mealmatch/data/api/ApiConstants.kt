package com.example.mealmatch.data.api

import com.example.mealmatch.BuildConfig

object ApiConstants {
    const val BASE_URL: String = BuildConfig.MEALDB_BASE_URL

    const val CONNECT_TIMEOUT_SECONDS = 15L
    const val READ_TIMEOUT_SECONDS = 20L
    const val WRITE_TIMEOUT_SECONDS = 20L

    const val HTTP_CACHE_DIRECTORY = "http_cache"
    const val HTTP_CACHE_SIZE_BYTES = 10L * 1024L * 1024L
    const val ONLINE_CACHE_MAX_AGE_SECONDS = 300
    const val OFFLINE_CACHE_MAX_STALE_DAYS = 7

    const val ENDPOINT_SEARCH = "search.php"
    const val ENDPOINT_LOOKUP = "lookup.php"
    const val ENDPOINT_RANDOM = "random.php"
    const val ENDPOINT_FILTER = "filter.php"
    const val ENDPOINT_CATEGORIES = "categories.php"
    const val ENDPOINT_LIST = "list.php"

    const val PARAM_SEARCH_NAME = "s"
    const val PARAM_SEARCH_FIRST_LETTER = "f"
    const val PARAM_LOOKUP_ID = "i"
    const val PARAM_FILTER_INGREDIENT = "i"
    const val PARAM_FILTER_CATEGORY = "c"
    const val PARAM_FILTER_AREA = "a"
    const val PARAM_LIST_AREAS = "a"
    const val PARAM_LIST_INGREDIENTS = "i"
    const val LIST_VALUE = "list"
}
