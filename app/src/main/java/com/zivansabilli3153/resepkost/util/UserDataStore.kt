package com.zivansabilli3153.resepkost.util

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.zivansabilli3153.resepkost.model.User
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.userDataStore by preferencesDataStore(name = "user_preferences")

class UserDataStore(
    private val context: Context
) {
    private val nameKey = stringPreferencesKey("name")
    private val emailKey = stringPreferencesKey("email")
    private val photoUrlKey = stringPreferencesKey("photo_url")

    val userFlow: Flow<User> = context.userDataStore.data.map { preferences ->
        User(
            name = preferences[nameKey] ?: "",
            email = preferences[emailKey] ?: "",
            photoUrl = preferences[photoUrlKey] ?: ""
        )
    }

    suspend fun saveUser(user: User) {
        context.userDataStore.edit { preferences ->
            preferences[nameKey] = user.name
            preferences[emailKey] = user.email
            preferences[photoUrlKey] = user.photoUrl
        }
    }

    suspend fun clearUser() {
        context.userDataStore.edit { preferences ->
            preferences.remove(nameKey)
            preferences.remove(emailKey)
            preferences.remove(photoUrlKey)
        }
    }
}
