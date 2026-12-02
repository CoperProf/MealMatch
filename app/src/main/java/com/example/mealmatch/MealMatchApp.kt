package com.example.mealmatch

import android.app.Application
import com.example.mealmatch.di.AppContainer

/** Point d'entrée de l'application : crée le conteneur d'assemblage (D-102). */
class MealMatchApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
