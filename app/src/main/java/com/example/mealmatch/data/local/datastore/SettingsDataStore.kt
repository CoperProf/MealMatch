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
 * Préférences de l'utilisateur, enregistrées avec DataStore dans le fichier « settings ».
 * Le thème est stocké en texte (« LIGHT » ou « DARK ») sous la clé theme_mode.
 * DataStore interdit deux instances sur le même fichier : celle-ci est créée une seule fois par le conteneur.
 */
class SettingsDataStore(private val dataStore: DataStore<Preferences>) {

    /**
     * Préférences actuelles, puis chaque changement. Si le fichier est illisible, les valeurs par défaut
     * sont utilisées au lieu de faire planter l'application.
     */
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

    /**
     * Enregistre le thème. L'écriture est atomique : le fichier n'est jamais à moitié écrit.
     * À appeler depuis une portée liée à l'application, pour que la sauvegarde ne soit pas annulée.
     */
    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { preferences -> preferences[THEME_MODE] = mode.name }
    }

    companion object {
        private const val TAG = "SettingsDataStore"
        const val FILE_NAME = "settings"
        private val THEME_MODE = stringPreferencesKey("theme_mode")

        /**
         * Crée l'accès au fichier.
         * @param scope portée dans laquelle DataStore lit et écrit ; elle doit vivre aussi longtemps que l'application.
         */
        fun create(context: Context, scope: CoroutineScope): SettingsDataStore =
            SettingsDataStore(
                PreferenceDataStoreFactory.create(
                    scope = scope,
                    produceFile = { context.applicationContext.preferencesDataStoreFile(FILE_NAME) }
                )
            )
    }
}
