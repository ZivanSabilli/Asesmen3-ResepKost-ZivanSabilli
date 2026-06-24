package com.zivansabilli3153.resepkost.ui.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zivansabilli3153.resepkost.data.RecipeRepository
import com.zivansabilli3153.resepkost.model.User
import com.zivansabilli3153.resepkost.network.ApiStatus
import com.zivansabilli3153.resepkost.util.SettingsDataStore
import com.zivansabilli3153.resepkost.util.UserDataStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(
    private val repository: RecipeRepository,
    private val settingsDataStore: SettingsDataStore,
    private val userDataStore: UserDataStore
) : ViewModel() {

    val recipes = repository.recipes.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val showList = settingsDataStore.showListFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = true
    )

    val theme = settingsDataStore.themeFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = "blue"
    )

    val user = userDataStore.userFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = User()
    )

    private val _apiStatus = MutableStateFlow(ApiStatus.SUCCESS)
    val apiStatus = _apiStatus.asStateFlow()

    private val _errorMessage = MutableStateFlow("")
    val errorMessage = _errorMessage.asStateFlow()

    fun refreshRecipes(userId: String) {
        if (userId.isBlank()) return

        viewModelScope.launch {
            _apiStatus.value = ApiStatus.LOADING
            _errorMessage.value = ""

            try {
                repository.refreshRecipes(userId)
                _apiStatus.value = ApiStatus.SUCCESS
            } catch (exception: Exception) {
                _apiStatus.value = ApiStatus.FAILED
                _errorMessage.value = exception.message ?: "Data gagal dimuat. Periksa koneksi internet."
            }
        }
    }

    fun changeLayout(showList: Boolean) {
        viewModelScope.launch {
            settingsDataStore.saveShowList(showList)
        }
    }

    fun changeTheme(theme: String) {
        viewModelScope.launch {
            settingsDataStore.saveTheme(theme)
        }
    }

    fun saveUser(user: User) {
        viewModelScope.launch {
            userDataStore.saveUser(user)
        }
    }

    fun logout() {
        viewModelScope.launch {
            userDataStore.clearUser()
        }
    }
}