package com.example.avwsfetest.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.avwsfetest.repository.AuthRepository
import com.example.avwsfetest.repository.CartRepository
import com.example.avwsfetest.repository.ProductRepository
import com.example.avwsfetest.util.ApiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class AuthUiEvent {
    data object AuthSuccess : AuthUiEvent()
    data object RegisterComplete : AuthUiEvent()
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val authRepository: AuthRepository,
    private val productRepository: ProductRepository,
    private val cartRepository: CartRepository,
) : ViewModel() {

    private val pendingProductId: Int? = savedStateHandle.get<Int>("pendingProductId")?.takeIf { it > 0 }

    private val _loginState = MutableStateFlow<ApiState<Unit>?>(null)
    val loginState: StateFlow<ApiState<Unit>?> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow<ApiState<Unit>?>(null)
    val registerState: StateFlow<ApiState<Unit>?> = _registerState.asStateFlow()

    private val _events = MutableSharedFlow<AuthUiEvent>()
    val events: SharedFlow<AuthUiEvent> = _events.asSharedFlow()

    fun login(username: String, password: String) {
        if (username.isBlank() || password.isBlank()) {
            _loginState.value = ApiState.Error("Username and password required")
            return
        }
        viewModelScope.launch {
            _loginState.value = ApiState.Loading
            when (val result = authRepository.login(username, password)) {
                is ApiState.Success -> {
                    completePendingAddToCart()
                    _loginState.value = null
                    _events.emit(AuthUiEvent.AuthSuccess)
                }
                is ApiState.Error -> _loginState.value = result
                ApiState.Loading -> Unit
            }
        }
    }

    fun register(email: String, username: String, password: String) {
        if (email.isBlank() || username.isBlank() || password.isBlank()) {
            _registerState.value = ApiState.Error("Fill in all fields")
            return
        }
        viewModelScope.launch {
            _registerState.value = ApiState.Loading
            when (val result = authRepository.register(email, username, password)) {
                is ApiState.Success -> {
                    _registerState.value = null
                    _events.emit(AuthUiEvent.RegisterComplete)
                }
                is ApiState.Error -> _registerState.value = result
                ApiState.Loading -> Unit
            }
        }
    }

    fun clearLoginState() {
        _loginState.value = null
    }

    fun clearRegisterState() {
        _registerState.value = null
    }

    private suspend fun completePendingAddToCart() {
        val id = pendingProductId ?: return
        val product = (productRepository.getProduct(id) as? ApiState.Success)?.data ?: return
        cartRepository.addProduct(product)
    }
}