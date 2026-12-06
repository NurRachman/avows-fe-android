package com.example.avwsfetest.repository

import com.example.avwsfetest.data.local.CartDao
import com.example.avwsfetest.data.local.OrderDao
import com.example.avwsfetest.data.local.SessionDataStore
import com.example.avwsfetest.data.local.UserSession
import com.example.avwsfetest.model.LoginRequest
import com.example.avwsfetest.model.NameDto
import com.example.avwsfetest.model.RegisterRequest
import com.example.avwsfetest.network.ApiService
import com.example.avwsfetest.util.ApiState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import retrofit2.HttpException
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val sessionDataStore: SessionDataStore,
    private val cartDao: CartDao,
    private val orderDao: OrderDao,
) : AuthRepository {

    override val session: Flow<UserSession?> = sessionDataStore.session

    override suspend fun isLoggedIn(): Boolean = sessionDataStore.session.first() != null

    override suspend fun login(username: String, password: String): ApiState<Unit> = try {
        val response = apiService.login(LoginRequest(username, password))
        sessionDataStore.saveSession(token = response.token, username = username)
        ApiState.Success(Unit)
    } catch (e: Exception) {
        ApiState.Error(e.apiMessage())
    }

    override suspend fun register(
        email: String,
        username: String,
        password: String,
    ): ApiState<Unit> = try {
        apiService.register(
            RegisterRequest(
                email = email,
                username = username,
                password = password,
                phone = "0000000000",
                name = NameDto(firstname = "User", lastname = "Account"),
            ),
        )
        ApiState.Success(Unit)
    } catch (e: Exception) {
        ApiState.Error(e.apiMessage())
    }

    override suspend fun logout() {
        sessionDataStore.clearSession()
        cartDao.clear()
        orderDao.clearAll()
    }

    private fun Exception.apiMessage(): String {
        if (this is HttpException) {
            val body = response()?.errorBody()?.string()?.trim()
            if (!body.isNullOrBlank()) return body
            return "HTTP ${code()}: ${message()}"
        }
        return message ?: "Request failed"
    }
}