package com.example.avwsfetest.repository

import com.example.avwsfetest.data.local.UserSession
import com.example.avwsfetest.util.ApiState
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val session: Flow<UserSession?>
    suspend fun isLoggedIn(): Boolean
    suspend fun login(username: String, password: String): ApiState<Unit>
    suspend fun register(email: String, username: String, password: String): ApiState<Unit>
    suspend fun logout()
}