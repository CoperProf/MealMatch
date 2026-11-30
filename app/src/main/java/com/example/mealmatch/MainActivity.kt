package com.example.mealmatch

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.mealmatch.domain.model.UserSettings
import com.example.mealmatch.ui.theme.MealMatchTheme

/**
 * Seule activité : applique le thème et accueillera la navigation.
 * Aucune logique métier ici (consigne du projet).
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as MealMatchApp).container

        setContent {
            // Q-082, option A : rien n'est dessiné tant que le thème n'a pas été lu.
            val settings: UserSettings? by container.settingsRepository.settings
                .collectAsStateWithLifecycle(initialValue = null)

            settings?.let { loaded ->
                MealMatchTheme(themeMode = loaded.themeMode) {
                    // Contenu provisoire : les écrans arrivent après la validation de la phase 8.
                    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.headlineMedium
                            )
                        }
                    }
                }
            }
        }
    }
}
