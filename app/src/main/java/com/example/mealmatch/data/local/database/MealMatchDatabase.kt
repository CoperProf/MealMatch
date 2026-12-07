package com.example.mealmatch.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.mealmatch.data.local.dao.FavoriteMealDao
import com.example.mealmatch.data.local.entity.FavoriteMealEntity
import com.example.mealmatch.data.local.entity.FavoriteMealIngredientEntity

/**
 * Base de données Room qui contient les favoris.
 * Une seule instance existe, créée par le conteneur : ouvrir plusieurs fois la même base poserait problème.
 * Le schéma est exporté dans app/schemas pour pouvoir écrire des migrations plus tard.
 */
@Database(
    entities = [
        FavoriteMealEntity::class,
        FavoriteMealIngredientEntity::class
    ],
    version = MealMatchDatabase.VERSION,
    exportSchema = true
)
abstract class MealMatchDatabase : RoomDatabase() {

    /** Accès aux requêtes sur les favoris ; l'implémentation est générée par Room. */
    abstract fun favoriteMealDao(): FavoriteMealDao

    companion object {
        /** À augmenter à chaque changement de tables, avec une migration. */
        const val VERSION = 1
        const val FILE_NAME = "mealmatch.db"

        /**
         * Ouvre la base.
         * @param allowDestructiveMigration si vrai, une base d'une ancienne version est effacée au lieu
         * de planter. Utilisé seulement en débogage, pour ne jamais perdre les favoris d'un utilisateur.
         */
        fun create(context: Context, allowDestructiveMigration: Boolean): MealMatchDatabase {
            val builder = Room.databaseBuilder(
                context.applicationContext,
                MealMatchDatabase::class.java,
                FILE_NAME
            )
            if (allowDestructiveMigration) {
                builder.fallbackToDestructiveMigration(dropAllTables = true)
            }
            return builder.build()
        }
    }
}
