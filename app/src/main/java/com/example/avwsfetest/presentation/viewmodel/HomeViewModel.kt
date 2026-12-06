package com.example.avwsfetest.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.avwsfetest.data.local.UserSession
import com.example.avwsfetest.model.ProductDto
import com.example.avwsfetest.repository.AddToCartResult
import com.example.avwsfetest.repository.AuthRepository
import com.example.avwsfetest.repository.CartRepository
import com.example.avwsfetest.repository.ProductRepository
import com.example.avwsfetest.util.ApiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val productsState: ApiState<List<ProductDto>> = ApiState.Loading,
    val allProducts: List<ProductDto> = emptyList(),
    val searchQuery: String = "",
    val profileSheetVisible: Boolean = false,
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val authRepository: AuthRepository,
    private val cartRepository: CartRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _effects = MutableSharedFlow<CartUiEffect>()
    val effects: SharedFlow<CartUiEffect> = _effects.asSharedFlow()

    val cartItemCount: StateFlow<Int> = cartRepository.observeItemCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val session: StateFlow<UserSession?> = authRepository.session
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    init {
        loadProducts()
    }

    fun loadProducts() {
        viewModelScope.launch {
            _uiState.update { it.copy(productsState = ApiState.Loading) }
            when (val result = productRepository.getProducts()) {
                is ApiState.Success -> {
                    val products = result.data
                    _uiState.update { state ->
                        state.copy(
                            productsState = ApiState.Success(applySearch(products, state.searchQuery)),
                            allProducts = products,
                        )
                    }
                }
                is ApiState.Error -> _uiState.update { it.copy(productsState = result) }
                ApiState.Loading -> Unit
            }
        }
    }

    fun updateSearch(query: String) {
        _uiState.update { state ->
            val visible = applySearch(state.allProducts, query)
            state.copy(
                searchQuery = query,
                productsState = if (state.allProducts.isNotEmpty()) ApiState.Success(visible) else state.productsState,
            )
        }
    }

    fun addToCart(product: ProductDto, quantity: Int) {
        viewModelScope.launch {
            when (cartRepository.addProduct(product, quantity)) {
                AddToCartResult.Added -> _effects.emit(CartUiEffect.AddedToCart)
                AddToCartResult.AuthRequired -> _effects.emit(CartUiEffect.NavigateToLogin(product.id))
            }
        }
    }

    fun setProfileSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(profileSheetVisible = visible) }
    }

    fun logout() {
        viewModelScope.launch { authRepository.logout() }
    }

    private fun applySearch(products: List<ProductDto>, query: String): List<ProductDto> {
        if (query.isBlank()) return products.sortedBy { it.title }
        val q = query.trim().lowercase()
        return products.filter {
            it.title.lowercase().contains(q) || it.category.lowercase().contains(q)
        }.sortedBy { it.title }
    }
}