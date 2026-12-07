package com.example.mealmatch.data.repository

import com.example.mealmatch.data.local.datastore.SettingsDataStore
import com.example.mealmatch.domain.model.ThemeMode
import com.example.mealmatch.domain.model.UserSettings
import com.example.mealmatch.domain.repository.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/**
 * Implémentation des préférences avec DataStore. L'écriture est lancée dans la portée de l'application,
 * pour qu'elle ne soit pas annulée si l'écran Paramètres se ferme juste après le choix.
 */
class SettingsRepositoryImpl(
    private val dataStore: SettingsDataStore,
    private val applicationScope: CoroutineScope
) : SettingsRepository {

    override val settings: Flow<UserSettings> = dataStore.settings

    override fun setThemeMode(mode: ThemeMode) {
        applicationScope.launch { dataStore.setThemeMode(mode) }
    }
}
