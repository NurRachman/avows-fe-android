package com.example.avwsfetest.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.avwsfetest.model.ProductDto
import com.example.avwsfetest.repository.AddToCartResult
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

@HiltViewModel
class ProductDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val productRepository: ProductRepository,
    private val cartRepository: CartRepository,
) : ViewModel() {

    private val productId: Int = checkNotNull(savedStateHandle["productId"])

    private val _productState = MutableStateFlow<ApiState<ProductDto>>(ApiState.Loading)
    val productState: StateFlow<ApiState<ProductDto>> = _productState.asStateFlow()

    private val _effects = MutableSharedFlow<CartUiEffect>()
    val effects: SharedFlow<CartUiEffect> = _effects.asSharedFlow()

    init {
        loadProduct()
    }

    fun loadProduct() {
        viewModelScope.launch {
            _productState.value = ApiState.Loading
            _productState.value = productRepository.getProduct(productId)
        }
    }

    fun addToCart(quantity: Int = 1) {
        viewModelScope.launch {
            val product = (_productState.value as? ApiState.Success)?.data ?: return@launch
            when (cartRepository.addProduct(product, quantity)) {
                AddToCartResult.Added -> _effects.emit(CartUiEffect.AddedToCart)
                AddToCartResult.AuthRequired -> _effects.emit(CartUiEffect.NavigateToLogin(productId))
            }
        }
    }
}