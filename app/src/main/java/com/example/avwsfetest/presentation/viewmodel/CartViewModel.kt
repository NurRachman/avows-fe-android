package com.example.avwsfetest.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.avwsfetest.data.local.CartItemEntity
import com.example.avwsfetest.data.local.OrderDao
import com.example.avwsfetest.repository.CartRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CartViewModel @Inject constructor(
    private val cartRepository: CartRepository,
    private val orderDao: OrderDao,
) : ViewModel() {

    val cartItems: StateFlow<List<CartItemEntity>> = cartRepository.observeCart()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _checkoutError = MutableStateFlow<String?>(null)
    val checkoutError: StateFlow<String?> = _checkoutError.asStateFlow()

    private val _effects = MutableSharedFlow<CartUiEffect>()
    val effects: SharedFlow<CartUiEffect> = _effects.asSharedFlow()

    fun updateQuantity(productId: Int, quantity: Int) {
        viewModelScope.launch { cartRepository.updateQuantity(productId, quantity) }
    }

    fun remove(productId: Int) {
        viewModelScope.launch { cartRepository.remove(productId) }
    }

    fun clearCheckoutError() {
        _checkoutError.value = null
    }

    fun checkout() {
        viewModelScope.launch {
            _checkoutError.value = null
            val cart = cartRepository.getCartItems()
            if (cart.isEmpty()) {
                _checkoutError.value = "Cart is empty"
                return@launch
            }
            val orderId = orderDao.createOrderFromCart(
                cart = cart,
                createdAtMillis = System.currentTimeMillis(),
            )
            cartRepository.clear()
            _effects.emit(CartUiEffect.NavigateToOrderSummary(orderId))
        }
    }
}