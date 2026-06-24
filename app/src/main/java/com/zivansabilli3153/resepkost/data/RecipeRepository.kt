package com.zivansabilli3153.resepkost.data

import android.content.Context
import android.net.Uri
import com.zivansabilli3153.resepkost.network.RecipeApi
import com.zivansabilli3153.resepkost.network.RecipeApiService
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

class RecipeRepository(
    private val recipeDao: RecipeDao,
    private val recipeApiService: RecipeApiService = RecipeApi.service
) {
    val recipes = recipeDao.getAllRecipes()

    suspend fun refreshRecipes(userId: String) {
        val apiRecipes = recipeApiService.getRecipes(userId)

        val userRecipesOnly = apiRecipes
            .filter { recipeApiModel ->
                recipeApiModel.mine == 1
            }
            .map { recipeApiModel ->
                recipeApiModel.toRecipe(ownerEmail = userId)
            }

        recipeDao.clearServerRecipes()
        recipeDao.insertRecipes(userRecipesOnly)
    }

    suspend fun uploadRecipe(
        context: Context,
        userId: String,
        title: String,
        description: String,
        imageUriString: String
    ) {
        val imageFile = createTempImageFile(
            context = context,
            imageUriString = imageUriString
        )

        val textMediaType = "text/plain".toMediaTypeOrNull()
        val imageMediaType = "image/jpeg".toMediaTypeOrNull()

        val userIdBody = userId.toRequestBody(textMediaType)
        val titleBody = title.toRequestBody(textMediaType)
        val descriptionBody = description.toRequestBody(textMediaType)

        val imageBody = imageFile.asRequestBody(imageMediaType)
        val imagePart = MultipartBody.Part.createFormData(
            name = "image",
            filename = imageFile.name,
            body = imageBody
        )

        val response = recipeApiService.postRecipe(
            userId = userIdBody,
            title = titleBody,
            description = descriptionBody,
            image = imagePart
        )

        if (response.status.equals("error", ignoreCase = true)) {
            throw IllegalStateException(
                response.message.ifBlank {
                    "Data resep gagal dikirim ke server."
                }
            )
        }
    }

    suspend fun deleteRecipeFromServer(
        userId: String,
        serverId: String
    ) {
        val response = recipeApiService.deleteRecipe(
            userId = userId,
            id = serverId
        )

        if (response.status.equals("error", ignoreCase = true)) {
            throw IllegalStateException(
                response.message.ifBlank {
                    "Data resep gagal dihapus dari server."
                }
            )
        }
    }

    suspend fun deleteRecipeSmart(
        userId: String,
        recipe: Recipe
    ) {
        if (recipe.fromServer && recipe.serverId.isNotBlank()) {
            try {
                deleteRecipeFromServer(
                    userId = userId,
                    serverId = recipe.serverId
                )
            } catch (_: Exception) {
                // Kalau server gagal hapus, tetap hapus dari tampilan lokal.
            }

            recipeDao.deleteRecipe(recipe)
        } else {
            recipeDao.deleteRecipe(recipe)
        }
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

    private fun createTempImageFile(
        context: Context,
        imageUriString: String
    ): File {
        val imageUri = Uri.parse(imageUriString)
        val file = File.createTempFile(
            "resepkost_",
            ".jpg",
            context.cacheDir
        )

        val inputStream = context.contentResolver.openInputStream(imageUri)
            ?: throw IllegalArgumentException("Gambar tidak dapat dibaca.")

        inputStream.use { input ->
            file.outputStream().use { output ->
                input.copyTo(output)
            }
        }

        return file
    }
}