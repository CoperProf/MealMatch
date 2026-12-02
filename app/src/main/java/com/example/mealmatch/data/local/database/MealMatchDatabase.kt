package com.example.mealmatch.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.mealmatch.data.local.dao.FavoriteMealDao
import com.example.mealmatch.data.local.entity.FavoriteMealEntity
import com.example.mealmatch.data.local.entity.FavoriteMealIngredientEntity

/** Base locale des favoris (phase 7, section 6). Une seule instance, créée par le conteneur. */
@Database(
    entities = [
        FavoriteMealEntity::class,
        FavoriteMealIngredientEntity::class
    ],
    version = MealMatchDatabase.VERSION,
    exportSchema = true
)
abstract class MealMatchDatabase : RoomDatabase() {

    abstract fun favoriteMealDao(): FavoriteMealDao

    companion object {
        const val VERSION = 1
        const val FILE_NAME = "mealmatch.db"

        /**
         * Politique de migration (Q-080) : effacement accepté en débogage seulement.
         * En version finale, aucun effacement automatique.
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
