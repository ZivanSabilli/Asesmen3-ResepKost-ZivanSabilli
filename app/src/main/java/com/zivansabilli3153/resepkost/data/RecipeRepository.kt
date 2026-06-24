package com.zivansabilli3153.resepkost.data

import com.zivansabilli3153.resepkost.network.RecipeApi
import com.zivansabilli3153.resepkost.network.RecipeApiService

class RecipeRepository(
    private val recipeDao: RecipeDao,
    private val recipeApiService: RecipeApiService = RecipeApi.service
) {
    val recipes = recipeDao.getAllRecipes()

    suspend fun refreshRecipes(userId: String) {
        val apiRecipes = recipeApiService.getRecipes(userId)
        val localRecipes = apiRecipes.map { recipeApiModel ->
            recipeApiModel.toRecipe(ownerEmail = userId)
        }

        recipeDao.clearServerRecipes()
        recipeDao.insertRecipes(localRecipes)
    }

    suspend fun getRecipeById(id: Long): Recipe? {
        return recipeDao.getRecipeById(id)
    }

    suspend fun insertRecipe(recipe: Recipe) {
        recipeDao.insertRecipe(recipe)
    }

    suspend fun updateRecipe(recipe: Recipe) {
        recipeDao.updateRecipe(recipe)
    }

    suspend fun deleteRecipe(recipe: Recipe) {
        recipeDao.deleteRecipe(recipe)
    }
}
