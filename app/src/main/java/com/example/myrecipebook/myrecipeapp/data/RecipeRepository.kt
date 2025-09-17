package com.example.myrecipebook.myrecipeapp.data

import android.content.Context


class RecipeRepository(context: Context) {
    private val recipeDao = RecipeDatabase.getDatabase(context).recipeDao()

    suspend fun insert(recipe: Recipe) = recipeDao.insert(recipe)
    suspend fun getAllRecipes() = recipeDao.getAllRecipes()
    suspend fun getRecipeById(id: Int) = recipeDao.getRecipeById(id)
    suspend fun update(recipe: Recipe) = recipeDao.update(recipe)
    suspend fun delete(recipe: Recipe) = recipeDao.delete(recipe)
}
