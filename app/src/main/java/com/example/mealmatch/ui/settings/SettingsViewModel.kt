package com.example.mealmatch.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mealmatch.domain.model.ThemeMode
import com.example.mealmatch.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Deux états seulement : thème pas encore lu, ou choix affiché. */
sealed interface SettingsUiState {
    /** Préférences pas encore lues. */
    data object Loading : SettingsUiState
    /** Thème actuellement choisi. */
    data class Success(val themeMode: ThemeMode) : SettingsUiState
}

/** ViewModel des paramètres : lit et modifie le thème. */
class SettingsViewModel(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = settingsRepository.settings
        .map { SettingsUiState.Success(it.themeMode) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = SettingsUiState.Loading
        )

    /** Enregistre le thème choisi ; toute l'application change aussitôt. */
    fun onThemeSelected(mode: ThemeMode) = settingsRepository.setThemeMode(mode)

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
