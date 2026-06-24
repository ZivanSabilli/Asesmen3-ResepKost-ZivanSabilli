package com.zivansabilli3153.resepkost.ui.screen

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zivansabilli3153.resepkost.data.Recipe
import com.zivansabilli3153.resepkost.data.RecipeRepository
import com.zivansabilli3153.resepkost.model.User
import com.zivansabilli3153.resepkost.util.LoginSession
import com.zivansabilli3153.resepkost.util.UserDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class DetailUiState(
    val title: String = "",
    val category: String = "",
    val duration: String = "",
    val ingredients: String = "",
    val steps: String = "",
    val imageUrl: String = "",
    val isSaving: Boolean = false,
    val isDeleting: Boolean = false,
    val errorMessage: String? = null
)

class DetailViewModel(
    private val repository: RecipeRepository,
    private val userDataStore: UserDataStore
) : ViewModel() {

    var uiState by mutableStateOf(DetailUiState())
        private set

    private var currentRecipe: Recipe? = null

    fun loadRecipe(id: Long) {
        if (id == 0L) {
            currentRecipe = null
            uiState = DetailUiState()
            return
        }

        viewModelScope.launch {
            val recipe = repository.getRecipeById(id)
            currentRecipe = recipe

            if (recipe != null) {
                uiState = DetailUiState(
                    title = recipe.title,
                    category = recipe.category,
                    duration = recipe.duration,
                    ingredients = recipe.ingredients,
                    steps = recipe.steps,
                    imageUrl = recipe.imageUrl
                )
            }
        }
    }

    fun updateTitle(value: String) {
        uiState = uiState.copy(title = value, errorMessage = null)
    }

    fun updateCategory(value: String) {
        uiState = uiState.copy(category = value, errorMessage = null)
    }

    fun updateDuration(value: String) {
        uiState = uiState.copy(duration = value, errorMessage = null)
    }

    fun updateIngredients(value: String) {
        uiState = uiState.copy(ingredients = value, errorMessage = null)
    }

    fun updateSteps(value: String) {
        uiState = uiState.copy(steps = value, errorMessage = null)
    }

    fun updateImageUrl(value: String) {
        uiState = uiState.copy(imageUrl = value, errorMessage = null)
    }

    fun showError(message: String) {
        uiState = uiState.copy(errorMessage = message)
    }

    private suspend fun getLoggedInUser(): User {
        val userFromSession = LoginSession.user
        if (userFromSession.email.isNotBlank()) return userFromSession

        val userFromStore = userDataStore.userFlow.first()
        if (userFromStore.email.isNotBlank()) {
            LoginSession.user = userFromStore
        }

        return userFromStore
    }

    fun saveRecipe(
        id: Long,
        context: Context,
        onSuccess: () -> Unit
    ) {
        if (
            uiState.title.isBlank() ||
            uiState.category.isBlank() ||
            uiState.duration.isBlank() ||
            uiState.ingredients.isBlank() ||
            uiState.steps.isBlank()
        ) {
            uiState = uiState.copy(errorMessage = "Semua data wajib diisi.")
            return
        }

        if (uiState.imageUrl.isBlank()) {
            uiState = uiState.copy(errorMessage = "Gambar resep wajib dipilih.")
            return
        }

        viewModelScope.launch {
            val currentUser = getLoggedInUser()

            if (currentUser.email.isBlank()) {
                uiState = uiState.copy(errorMessage = "Anda belum login. Silakan kembali ke halaman utama lalu login ulang.")
                return@launch
            }

            uiState = uiState.copy(isSaving = true, errorMessage = null)

            try {
                if (id == 0L) {
                    try {
                        repository.uploadRecipe(
                            context = context.applicationContext,
                            userId = currentUser.email,
                            title = uiState.title,
                            description = buildRecipeDescription(),
                            imageUriString = uiState.imageUrl
                        )

                        repository.refreshRecipes(currentUser.email)
                    } catch (_: Exception) {
                        val localRecipe = Recipe(
                            title = uiState.title,
                            category = uiState.category,
                            duration = uiState.duration,
                            ingredients = uiState.ingredients,
                            steps = uiState.steps,
                            imageUrl = uiState.imageUrl,
                            ownerEmail = currentUser.email,
                            isPrivate = true,
                            fromServer = false
                        )

                        repository.insertRecipe(localRecipe)
                    }
                } else {
                    val recipe = Recipe(
                        id = id,
                        title = uiState.title,
                        category = uiState.category,
                        duration = uiState.duration,
                        ingredients = uiState.ingredients,
                        steps = uiState.steps,
                        createdAt = currentRecipe?.createdAt ?: System.currentTimeMillis(),
                        serverId = currentRecipe?.serverId ?: "",
                        imageId = currentRecipe?.imageId ?: "",
                        imageUrl = uiState.imageUrl,
                        ownerEmail = currentRecipe?.ownerEmail ?: currentUser.email,
                        isPrivate = currentRecipe?.isPrivate ?: true,
                        fromServer = currentRecipe?.fromServer ?: false
                    )

                    repository.updateRecipe(recipe)
                }

                uiState = uiState.copy(isSaving = false)
                onSuccess()
            } catch (exception: Exception) {
                uiState = uiState.copy(
                    isSaving = false,
                    errorMessage = exception.message ?: "Data resep gagal disimpan."
                )
            }
        }
    }

    fun deleteRecipe(
        id: Long,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val currentUser = getLoggedInUser()

            if (currentUser.email.isBlank()) {
                uiState = uiState.copy(errorMessage = "Anda belum login. Silakan login ulang.")
                return@launch
            }

            uiState = uiState.copy(isDeleting = true, errorMessage = null)

            try {
                val recipe = repository.getRecipeById(id)

                if (recipe == null) {
                    uiState = uiState.copy(
                        isDeleting = false,
                        errorMessage = "Data resep tidak ditemukan."
                    )
                    return@launch
                }

                if (recipe.fromServer && recipe.serverId.isNotBlank()) {
                    try {
                        repository.deleteRecipeFromServer(
                            userId = currentUser.email,
                            serverId = recipe.serverId
                        )
                    } catch (_: Exception) {
                        repository.deleteRecipe(recipe)
                    }
                } else {
                    repository.deleteRecipe(recipe)
                }

                uiState = uiState.copy(isDeleting = false)
                onSuccess()
            } catch (exception: Exception) {
                uiState = uiState.copy(
                    isDeleting = false,
                    errorMessage = exception.message ?: "Data resep gagal dihapus."
                )
            }
        }
    }

    private fun buildRecipeDescription(): String {
        return """
            Kategori: ${uiState.category}
            Durasi: ${uiState.duration}

            Bahan:
            ${uiState.ingredients}

            Langkah:
            ${uiState.steps}
        """.trimIndent()
    }
}