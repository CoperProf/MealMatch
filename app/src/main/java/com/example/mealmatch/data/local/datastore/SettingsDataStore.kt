package com.example.mealmatch.data.local.datastore

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import com.example.mealmatch.BuildConfig
import com.example.mealmatch.domain.model.ThemeMode
import com.example.mealmatch.domain.model.UserSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

/**
 * Préférences de l'utilisateur (phase 7, section 7) : une seule clé, theme_mode, stockée en texte.
 * Une seule instance par fichier, créée par le conteneur (R-53).
 */
class SettingsDataStore(private val dataStore: DataStore<Preferences>) {

    /** Lecture continue. Une lecture impossible ne plante jamais l'application (phase 7, 7.2). */
    val settings: Flow<UserSettings> = dataStore.data
        .catch { error ->
            if (error is IOException) {
                if (BuildConfig.DEBUG) Log.w(TAG, "Settings read failed", error)
                emit(emptyPreferences())
            } else {
                throw error
            }
        }
        .map { preferences ->
            UserSettings(themeMode = ThemeMode.fromStorage(preferences[THEME_MODE]))
        }

    /** Écriture atomique. L'appelant doit utiliser un contexte lié à l'application (R-47). */
    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { preferences -> preferences[THEME_MODE] = mode.name }
    }

    companion object {
        private const val TAG = "SettingsDataStore"
        const val FILE_NAME = "settings"
        private val THEME_MODE = stringPreferencesKey("theme_mode")

        /** scope : portée de coroutines de l'application, jamais celle d'un écran (R-47). */
        fun create(context: Context, scope: CoroutineScope): SettingsDataStore =
            SettingsDataStore(
                PreferenceDataStoreFactory.create(
                    scope = scope,
                    produceFile = { context.applicationContext.preferencesDataStoreFile(FILE_NAME) }
                )
            )
    }
}
