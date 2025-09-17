package com.example.myrecipebook.myrecipeapp.data


import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.myrecipebook.myrecipeapp.data.Recipe
import com.example.myrecipebook.myrecipeapp.data.RecipeDao

@Database(entities = [Recipe::class], version = 2, exportSchema = false) // ✅ incremented version
abstract class RecipeDatabase : RoomDatabase() {

    abstract fun recipeDao(): RecipeDao

    companion object {
        @Volatile
        private var INSTANCE: RecipeDatabase? = null

        fun getDatabase(context: Context): RecipeDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    RecipeDatabase::class.java,
                    "recipe_database"
                )
                    .fallbackToDestructiveMigration() // ✅ ensures app won't crash on schema change
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
