package com.example.avwsfetest.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore("session")

data class UserSession(
    val token: String,
    val username: String,
)

@Singleton
class SessionDataStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val tokenKey = stringPreferencesKey("token")
    private val usernameKey = stringPreferencesKey("username")

    val session: Flow<UserSession?> = context.sessionDataStore.data.map { prefs ->
        val token = prefs[tokenKey] ?: return@map null
        val username = prefs[usernameKey] ?: ""
        UserSession(token = token, username = username)
    }

    suspend fun saveSession(token: String, username: String) {
        context.sessionDataStore.edit { prefs ->
            prefs[tokenKey] = token
            prefs[usernameKey] = username
        }
    }

    suspend fun clearSession() {
        context.sessionDataStore.edit { it.clear() }
    }
}