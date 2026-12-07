package com.example.mealmatch

import android.app.Application
import com.example.mealmatch.di.AppContainer

/**
 * Classe Application, créée par Android avant tout écran.
 * Elle construit une seule fois le conteneur qui fournit les dépôts et les objets partagés.
 */
class MealMatchApp : Application() {

    /** Dépendances de l'application ; disponible dès que onCreate a été appelé. */
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
