package com.example.myrecipebook.myrecipeapp.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.myrecipebook.myrecipeapp.data.Recipe
import com.example.myrecipebook.myrecipeapp.data.RecipeRepository

class RecipeViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = RecipeRepository(application)

    suspend fun insert(recipe: Recipe) {
        repository.insert(recipe)
    }

    suspend fun getAllRecipes(): List<Recipe> {
        return repository.getAllRecipes()
    }

    suspend fun getRecipeById(id: Int): Recipe? {
        return repository.getRecipeById(id)
    }

    suspend fun update(recipe: Recipe) {
        repository.update(recipe)
    }


    suspend fun delete(recipe: Recipe) {
        repository.delete(recipe) // ✅ New function
    }
}